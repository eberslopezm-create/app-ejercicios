package gt.fuerzavital.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Pantalla de inicio: elegir día y número de series, e iniciar. */
class MainActivity : Activity() {

    private lateinit var prefs: SharedPreferences
    private var dia = Dia.A
    private var series = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Colores.fondo
        prefs = getSharedPreferences("ajustes", MODE_PRIVATE)
        series = prefs.getInt("series", 2)
        dia = diaSugerido()
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        dibujar()
    }

    /** Alterna A y B; el día C es opcional y no cambia la alternancia. */
    private fun diaSugerido(): Dia = when (prefs.getString("ultimoDia", null)) {
        Dia.A.name -> Dia.B
        Dia.B.name -> Dia.A
        else -> Dia.A
    }

    private fun dibujar() {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(32))
        }

        col.addView(texto("Fuerza Vital", 32f, negrita = true))
        col.addView(
            texto(
                "Tu rutina guiada por voz. Pon tu música en Spotify, ponte los audífonos e inicia.",
                15f, Colores.gris,
            ),
            parametros(4),
        )

        if (EstadoEntrenamiento.enCurso) {
            col.addView(
                boton("Volver al entrenamiento en curso", Colores.trabajo) {
                    startActivity(Intent(this, EntrenamientoActivity::class.java))
                },
                parametros(20),
            )
        }

        col.addView(texto("¿Qué día toca?", 20f, negrita = true), parametros(28))
        val sugerido = diaSugerido()
        Dia.values().forEach { d ->
            val minutos = Rutinas.duracionSegundos(Rutinas.construir(d, series)) / 60
            val etiqueta = if (d == sugerido) "  ·  sugerido" else ""
            val tarjeta = texto("${d.titulo}$etiqueta\n${d.resumen}\n≈ $minutos min", 15f).apply {
                setLineSpacing(0f, 1.15f)
                setPadding(dp(16), dp(14), dp(16), dp(14))
                val elegido = d == dia
                background = fondoRedondeado(
                    Colores.tarjeta, dp(14).toFloat(),
                    if (elegido) Colores.acento else Colores.borde, dp(if (elegido) 3 else 1),
                )
                setOnClickListener { dia = d; dibujar() }
            }
            col.addView(tarjeta, parametros(10))
        }

        col.addView(texto("Equipo para el ${dia.titulo.substringBefore(" ·")}", 20f, negrita = true), parametros(28))
        col.addView(
            texto(Rutinas.equipo(dia).joinToString("\n") { "• $it" }, 15f).apply {
                setLineSpacing(0f, 1.2f)
                setPadding(dp(16), dp(14), dp(16), dp(14))
                background = fondoRedondeado(Colores.tarjeta, dp(14).toFloat(), Colores.borde, dp(1))
            },
            parametros(10),
        )
        col.addView(
            texto("Los pesos son sugerencias para empezar: si terminas la serie muy fácil, sube un poco; si pierdes la técnica, baja.", 13f, Colores.gris),
            parametros(6),
        )

        if (dia != Dia.C) {
            col.addView(texto("Series por ejercicio", 20f, negrita = true), parametros(28))
            val fila = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            fila.addView(opcionSeries(2, "2 series\nsemanas 1 y 2"), parametros(0, 0, 1f).apply { marginEnd = dp(6) })
            fila.addView(opcionSeries(3, "3 series\nsemana 3 en adelante"), parametros(0, 0, 1f).apply { marginStart = dp(6) })
            col.addView(fila, parametros(10))
        }

        val pasos = Rutinas.construir(dia, series)
        col.addView(
            texto("Duración aproximada: ${formatoTiempo(Rutinas.duracionSegundos(pasos))} min", 15f, Colores.gris),
            parametros(20),
        )
        col.addView(boton("▶  Iniciar ${dia.titulo}") { iniciar() }, parametros(12))

        col.addView(
            texto(
                "Antes de iniciar, abre Spotify y pon tu música. Mientras la voz habla, la música baja de volumen " +
                    "y luego regresa. Los controles (anterior, pausa, siguiente) aparecen también en la pantalla bloqueada.",
                13f, Colores.gris,
            ),
            parametros(18),
        )

        setContentView(ScrollView(this).apply { setBackgroundColor(Colores.fondo); addView(col) })
    }

    private fun opcionSeries(n: Int, t: String): TextView = texto(t, 15f).apply {
        gravity = android.view.Gravity.CENTER
        setPadding(dp(10), dp(14), dp(10), dp(14))
        val elegido = n == series
        background = fondoRedondeado(
            Colores.tarjeta, dp(14).toFloat(),
            if (elegido) Colores.acento else Colores.borde, dp(if (elegido) 3 else 1),
        )
        setOnClickListener {
            series = n
            prefs.edit().putInt("series", n).apply()
            dibujar()
        }
    }

    private fun iniciar() {
        if (EstadoEntrenamiento.enCurso) {
            AlertDialog.Builder(this)
                .setTitle("Hay un entrenamiento en curso")
                .setMessage("¿Quieres terminarlo y empezar ${dia.titulo}?")
                .setPositiveButton("Empezar nuevo") { _, _ -> arrancar() }
                .setNegativeButton("Cancelar", null)
                .show()
        } else {
            arrancar()
        }
    }

    private fun arrancar() {
        val i = Intent(this, EntrenamientoService::class.java)
            .setAction(EntrenamientoService.ACCION_INICIAR)
            .putExtra(EntrenamientoService.EXTRA_DIA, dia.name)
            .putExtra(EntrenamientoService.EXTRA_SERIES, series)
        startForegroundService(i)
        startActivity(Intent(this, EntrenamientoActivity::class.java))
    }
}
