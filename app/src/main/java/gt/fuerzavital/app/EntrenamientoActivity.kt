package gt.fuerzavital.app

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.content.res.ColorStateList

/** Pantalla del entrenamiento en curso. El servicio lleva el tiempo; aquí solo se muestra. */
class EntrenamientoActivity : Activity() {

    private val bloque by lazy { texto("", 14f, Colores.acento, negrita = true) }
    private val titulo by lazy { texto("", 28f, negrita = true).apply { gravity = Gravity.CENTER } }
    private val detalle by lazy { texto("", 18f, Colores.gris).apply { gravity = Gravity.CENTER } }
    private val reloj by lazy {
        texto("0:00", 96f, negrita = true).apply {
            gravity = Gravity.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
    }
    private val barra by lazy {
        ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { max = 1000 }
    }
    private val siguiente by lazy { texto("", 16f, Colores.gris).apply { gravity = Gravity.CENTER } }
    private val general by lazy { texto("", 14f, Colores.gris).apply { gravity = Gravity.CENTER } }
    private val avisoVoz by lazy { texto("", 14f, Colores.acento).apply { gravity = Gravity.CENTER } }
    private val btnPausa by lazy { control(android.R.drawable.ic_media_pause) { EntrenamientoService.enviar(this, EntrenamientoService.ACCION_PAUSA) } }
    private val btnTerminar by lazy { boton("Terminar entrenamiento", Colores.tarjeta, Colores.gris, 15f) { confirmarTerminar() } }

    private val oyente: (Estado?) -> Unit = { e -> mostrar(e) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Colores.fondo

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(Colores.fondo)
            setPadding(dp(20), dp(32), dp(20), dp(24))
        }
        col.addView(bloque.apply { gravity = Gravity.CENTER }, parametros())
        col.addView(titulo, parametros(8))
        col.addView(detalle, parametros(6))
        col.addView(reloj, parametros(16))
        col.addView(barra, parametros(4))
        col.addView(siguiente, parametros(18))
        col.addView(general, parametros(6))
        col.addView(avisoVoz, parametros(10))

        val controles = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val tam = dp(76)
        controles.addView(
            control(android.R.drawable.ic_media_previous) { EntrenamientoService.enviar(this, EntrenamientoService.ACCION_ANTERIOR) },
            LinearLayout.LayoutParams(tam, tam).apply { marginEnd = dp(16) },
        )
        controles.addView(btnPausa, LinearLayout.LayoutParams(dp(92), dp(92)))
        controles.addView(
            control(android.R.drawable.ic_media_next) { EntrenamientoService.enviar(this, EntrenamientoService.ACCION_SIGUIENTE) },
            LinearLayout.LayoutParams(tam, tam).apply { marginStart = dp(16) },
        )
        col.addView(controles, parametros(28))
        col.addView(btnTerminar, parametros(28))

        setContentView(android.widget.ScrollView(this).apply {
            setBackgroundColor(Colores.fondo)
            isFillViewport = true
            addView(col)
        })
    }

    override fun onStart() {
        super.onStart()
        EstadoEntrenamiento.escuchar(oyente)
    }

    override fun onStop() {
        EstadoEntrenamiento.dejar(oyente)
        super.onStop()
    }

    private fun control(icono: Int, alTocar: () -> Unit) = ImageButton(this).apply {
        setImageResource(icono)
        imageTintList = ColorStateList.valueOf(Colores.texto)
        scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
        background = fondoRedondeado(Colores.tarjeta, dp(60).toFloat(), Colores.borde, dp(1))
        setOnClickListener { alTocar() }
    }

    private fun mostrar(e: Estado?) {
        if (e == null) { finish(); return }
        val p = e.paso
        val color = Colores.de(p.tipo)
        avisoVoz.text = e.avisoVoz ?: ""

        if (e.terminado) {
            bloque.text = e.dia.titulo.uppercase()
            titulo.text = "¡Terminaste!"
            detalle.text = "Toma agua y estira un poco más si lo necesitas."
            reloj.text = "✓"
            reloj.setTextColor(Colores.trabajo)
            barra.progress = 1000
            siguiente.text = ""
            general.text = ""
            btnPausa.isEnabled = false
            btnTerminar.text = "Volver al inicio"
            btnTerminar.setOnClickListener { finish() }
            return
        }

        bloque.text = p.bloque.uppercase() + if (e.pausado) "  ·  EN PAUSA" else ""
        titulo.text = p.titulo
        detalle.text = p.detalle
        reloj.text = formatoTiempo(e.restanteSeg)
        reloj.setTextColor(if (e.pausado) Colores.gris else color)
        barra.progressTintList = ColorStateList.valueOf(color)
        val total = p.segundos * 1000L
        barra.progress = (((total - e.restanteMs).coerceIn(0, total) * 1000) / total.coerceAtLeast(1)).toInt()
        siguiente.text = e.siguiente?.let { s ->
            "Después: ${s.titulo}" + if (s.detalle.isNotBlank()) " · ${s.detalle}" else ""
        } ?: "Después: fin"
        general.text = "Paso ${e.indice + 1} de ${e.pasos.size} · quedan ${formatoTiempo(e.restanteTotalSeg)} min"
        btnPausa.setImageResource(if (e.pausado) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause)
    }

    private fun confirmarTerminar() {
        AlertDialog.Builder(this)
            .setTitle("¿Terminar el entrenamiento?")
            .setMessage("Se detiene la rutina de hoy.")
            .setPositiveButton("Terminar") { _, _ ->
                EntrenamientoService.enviar(this, EntrenamientoService.ACCION_DETENER)
                finish()
            }
            .setNegativeButton("Seguir entrenando", null)
            .show()
    }
}
