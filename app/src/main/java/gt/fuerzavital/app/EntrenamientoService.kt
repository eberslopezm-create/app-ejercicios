package gt.fuerzavital.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.media.app.NotificationCompat.MediaStyle
import java.util.Locale

/**
 * Lleva el entrenamiento: avanza los pasos por tiempo, habla por los audífonos
 * bajando el volumen de la música mientras habla, y muestra los controles
 * (anterior / pausa / siguiente) en la notificación y la pantalla bloqueada.
 */
class EntrenamientoService : Service(), TextToSpeech.OnInitListener {

    companion object {
        const val ACCION_INICIAR = "gt.fuerzavital.INICIAR"
        const val ACCION_PAUSA = "gt.fuerzavital.PAUSA"
        const val ACCION_SIGUIENTE = "gt.fuerzavital.SIGUIENTE"
        const val ACCION_ANTERIOR = "gt.fuerzavital.ANTERIOR"
        const val ACCION_DETENER = "gt.fuerzavital.DETENER"
        const val EXTRA_DIA = "dia"
        const val EXTRA_SERIES = "series"

        private const val CANAL = "entrenamiento"
        private const val ID_NOTIFICACION = 42

        fun enviar(ctx: Context, accion: String) {
            ctx.startService(Intent(ctx, EntrenamientoService::class.java).setAction(accion))
        }
    }

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var audio: AudioManager
    private lateinit var tts: TextToSpeech
    private lateinit var sesion: MediaSessionCompat
    private var tonos: ToneGenerator? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private val atributosVoz = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val foco: AudioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(atributosVoz)
        .setOnAudioFocusChangeListener { }
        .build()
    private var conFoco = false

    private var ttsListo = false
    private var inicioPendiente = false
    private var avisoVoz: String? = null
    private var contadorFrases = 0

    private var dia = Dia.A
    private var series = 2
    private var pasos: List<Paso> = emptyList()
    private var indice = 0
    private var inicioPaso = 0L
    private var finPaso = 0L
    private var restantePausa = 0L
    private var pausado = false
    private var terminado = false
    private var corriendo = false
    private var ultimoSegundo = -1

    private val tic = object : Runnable {
        override fun run() {
            actualizar()
            if (corriendo) handler.postDelayed(this, 200)
        }
    }

    // ---------------- Ciclo de vida ----------------

    override fun onCreate() {
        super.onCreate()
        audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        tts = TextToSpeech(this, this)
        tonos = try { ToneGenerator(AudioManager.STREAM_MUSIC, 85) } catch (e: RuntimeException) { null }

        val canal = NotificationChannel(CANAL, "Entrenamiento", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Controles del entrenamiento en curso"
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(canal)

        sesion = MediaSessionCompat(this, "FuerzaVital").apply {
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() { if (pausado) alternarPausa() }
                override fun onPause() { if (!pausado) alternarPausa() }
                override fun onSkipToNext() = siguiente()
                override fun onSkipToPrevious() = anterior()
                override fun onStop() = detener()
            })
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACCION_INICIAR -> {
                dia = Dia.valueOf(intent.getStringExtra(EXTRA_DIA) ?: Dia.A.name)
                series = intent.getIntExtra(EXTRA_SERIES, 2)
                iniciar()
            }
            ACCION_PAUSA -> if (pasos.isNotEmpty()) alternarPausa() else stopSelf()
            ACCION_SIGUIENTE -> if (pasos.isNotEmpty()) siguiente() else stopSelf()
            ACCION_ANTERIOR -> if (pasos.isNotEmpty()) anterior() else stopSelf()
            ACCION_DETENER -> detener()
            else -> if (pasos.isEmpty()) stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        corriendo = false
        handler.removeCallbacksAndMessages(null)
        tts.stop()
        tts.shutdown()
        soltarFoco()
        tonos?.release()
        sesion.isActive = false
        sesion.release()
        wakeLock?.let { if (it.isHeld) it.release() }
        super.onDestroy()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val opciones = listOf("es-US", "es-MX", "es-419", "es-ES", "es").map { Locale.forLanguageTag(it) }
            val elegido = opciones.firstOrNull { tts.isLanguageAvailable(it) >= TextToSpeech.LANG_AVAILABLE }
            if (elegido != null) {
                tts.setLanguage(elegido)
            } else {
                avisoVoz = "No encontré la voz en español. Instálala en Ajustes › Sistema › Idioma › Texto a voz."
            }
            tts.setAudioAttributes(atributosVoz)
            tts.setSpeechRate(0.95f)
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) = revisarFoco()
                @Deprecated("Requerido por la API")
                override fun onError(utteranceId: String?) = revisarFoco()
                override fun onStop(utteranceId: String?, interrupted: Boolean) = revisarFoco()
            })
            ttsListo = true
        } else {
            avisoVoz = "El teléfono no tiene un motor de voz disponible. Instala \"Servicios de voz de Google\"."
        }
        if (inicioPendiente) {
            inicioPendiente = false
            irA(0)
        }
        publicar()
    }

    // ---------------- Control del entrenamiento ----------------

    private fun iniciar() {
        handler.removeCallbacksAndMessages(null)
        corriendo = false
        pasos = Rutinas.construir(dia, series)
        indice = 0
        pausado = false
        terminado = false

        ServiceCompat.startForeground(
            this, ID_NOTIFICACION, notificacion(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
        )
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "FuerzaVital:entrenamiento").apply {
            setReferenceCounted(false)
            acquire(2 * 60 * 60 * 1000L)
        }
        sesion.isActive = true

        if (!corriendo) {
            corriendo = true
            handler.post(tic)
        }
        if (ttsListo) irA(0) else {
            inicioPendiente = true
            // Mientras carga la voz, muestra el primer paso detenido.
            val p = pasos[0]
            inicioPaso = SystemClock.elapsedRealtime()
            finPaso = inicioPaso + p.segundos * 1000L
            publicar()
        }
    }

    private fun irA(nuevo: Int) {
        if (nuevo >= pasos.size) { terminar(); return }
        indice = nuevo.coerceAtLeast(0)
        val p = pasos[indice]
        val ahora = SystemClock.elapsedRealtime()
        inicioPaso = ahora
        finPaso = ahora + p.segundos * 1000L
        restantePausa = p.segundos * 1000L
        ultimoSegundo = -1
        hablar(p.voz, interrumpir = true)
        refrescar()
    }

    private fun actualizar() {
        if (terminado || pausado || inicioPendiente || pasos.isEmpty()) return
        val restante = finPaso - SystemClock.elapsedRealtime()
        if (restante <= 0) { irA(indice + 1); return }
        val seg = ((restante + 999) / 1000).toInt()
        if (seg != ultimoSegundo) {
            ultimoSegundo = seg
            val p = pasos[indice]
            p.avisos.filter { it.restantes == seg }.forEach { hablar(it.texto, interrumpir = false) }
            if (p.pitidos && seg in 1..3) {
                tonos?.startTone(ToneGenerator.TONE_PROP_BEEP, if (seg == 1) 300 else 120)
            }
            publicar()
            actualizarNotificacion()
        }
    }

    private fun alternarPausa() {
        if (terminado) return
        val ahora = SystemClock.elapsedRealtime()
        if (pausado) {
            finPaso = ahora + restantePausa
            inicioPaso = finPaso - pasos[indice].segundos * 1000L
            pausado = false
            hablar("Continuamos.", interrumpir = true)
        } else {
            restantePausa = (finPaso - ahora).coerceAtLeast(0)
            pausado = true
            hablar("Pausa.", interrumpir = true)
        }
        refrescar()
    }

    private fun siguiente() {
        if (terminado) return
        irA(indice + 1)
        if (pausado) refrescar()
    }

    private fun anterior() {
        if (terminado) return
        val transcurrido = if (pausado) pasos[indice].segundos * 1000L - restantePausa
        else SystemClock.elapsedRealtime() - inicioPaso
        // Como en un reproductor: si ya avanzó, reinicia el paso; si apenas empezó, regresa al anterior.
        irA(if (transcurrido > 4000) indice else indice - 1)
    }

    private fun terminar() {
        terminado = true
        corriendo = false
        getSharedPreferences("ajustes", MODE_PRIVATE).edit()
            .putString("ultimoDia", dia.name)
            .putLong("ultimaFecha", System.currentTimeMillis())
            .apply()
        publicar()
        cerrar()
    }

    private fun detener() {
        terminado = true
        corriendo = false
        tts.stop()
        EstadoEntrenamiento.publicar(null)
        cerrar()
    }

    private fun cerrar() {
        sesion.setPlaybackState(
            PlaybackStateCompat.Builder().setState(PlaybackStateCompat.STATE_STOPPED, 0, 0f).build(),
        )
        sesion.isActive = false
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        // Deja terminar la última frase antes de apagar el servicio.
        handler.postDelayed({ stopSelf() }, 4000)
    }

    // ---------------- Voz y sonido ----------------

    private fun hablar(texto: String, interrumpir: Boolean) {
        if (!ttsListo || texto.isBlank()) return
        if (!conFoco) {
            conFoco = audio.requestAudioFocus(foco) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
        contadorFrases++
        tts.speak(texto, if (interrumpir) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, "f$contadorFrases")
    }

    /** Cuando la voz calla, devuelve el volumen normal a la música. */
    private fun revisarFoco() {
        handler.postDelayed({ if (!tts.isSpeaking) soltarFoco() }, 400)
    }

    private fun soltarFoco() {
        if (conFoco) {
            audio.abandonAudioFocusRequest(foco)
            conFoco = false
        }
    }

    // ---------------- Pantalla, notificación y pantalla bloqueada ----------------

    private fun refrescar() {
        actualizarSesion()
        publicar()
        actualizarNotificacion()
    }

    private fun estado(): Estado? {
        if (pasos.isEmpty()) return null
        val restante = if (pausado || inicioPendiente) restantePausa.takeIf { it > 0 } ?: (pasos[indice].segundos * 1000L)
        else (finPaso - SystemClock.elapsedRealtime()).coerceAtLeast(0)
        return Estado(dia, series, pasos, indice, restante, pausado, terminado, avisoVoz)
    }

    private fun publicar() {
        if (pasos.isEmpty()) return
        EstadoEntrenamiento.publicar(estado())
    }

    private fun actualizarSesion() {
        if (pasos.isEmpty()) return
        val p = pasos[indice]
        val duracion = p.segundos * 1000L
        val restante = estado()?.restanteMs ?: duracion
        sesion.setMetadata(
            MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, p.titulo)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, p.detalle.ifBlank { p.bloque })
                .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, "${dia.titulo} · ${p.bloque}")
                .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, duracion)
                .build(),
        )
        sesion.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or PlaybackStateCompat.ACTION_PAUSE or
                        PlaybackStateCompat.ACTION_PLAY_PAUSE or PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                        PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or PlaybackStateCompat.ACTION_STOP,
                )
                .setState(
                    if (pausado) PlaybackStateCompat.STATE_PAUSED else PlaybackStateCompat.STATE_PLAYING,
                    (duracion - restante).coerceAtLeast(0),
                    if (pausado) 0f else 1f,
                )
                .build(),
        )
    }

    private fun intentAccion(accion: String, codigo: Int): PendingIntent =
        PendingIntent.getService(
            this, codigo, Intent(this, EntrenamientoService::class.java).setAction(accion),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    private fun notificacion(): Notification {
        val p = pasos.getOrNull(indice)
        val restante = estado()?.restanteSeg ?: 0
        val abrir = PendingIntent.getActivity(
            this, 0,
            Intent(this, EntrenamientoActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val texto = listOfNotNull(p?.detalle?.takeIf { it.isNotBlank() }, formatoTiempo(restante)).joinToString(" · ")
        return NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(p?.titulo ?: "Fuerza Vital")
            .setContentText(if (pausado) "En pausa · $texto" else texto)
            .setSubText(dia.titulo)
            .setContentIntent(abrir)
            .setDeleteIntent(intentAccion(ACCION_DETENER, 5))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .addAction(android.R.drawable.ic_media_previous, "Anterior", intentAccion(ACCION_ANTERIOR, 1))
            .addAction(
                if (pausado) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause,
                if (pausado) "Seguir" else "Pausa",
                intentAccion(ACCION_PAUSA, 2),
            )
            .addAction(android.R.drawable.ic_media_next, "Siguiente", intentAccion(ACCION_SIGUIENTE, 3))
            .setStyle(MediaStyle().setMediaSession(sesion.sessionToken).setShowActionsInCompactView(0, 1, 2))
            .build()
    }

    private fun actualizarNotificacion() {
        if (terminado || pasos.isEmpty()) return
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(ID_NOTIFICACION, notificacion())
    }
}
