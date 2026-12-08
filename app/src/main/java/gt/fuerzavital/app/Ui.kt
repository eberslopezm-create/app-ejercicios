package gt.fuerzavital.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/** Colores y piezas de interfaz compartidas (la interfaz se arma en código, sin XML). */
object Colores {
    val fondo = Color.parseColor("#101418")
    val tarjeta = Color.parseColor("#1C232B")
    val borde = Color.parseColor("#2C3640")
    val texto = Color.parseColor("#F2F4F5")
    val gris = Color.parseColor("#9AA5B1")
    val acento = Color.parseColor("#FF8A3D")
    val trabajo = Color.parseColor("#3DDC84")
    val descanso = Color.parseColor("#4FA3FF")
    val cardio = Color.parseColor("#FFD166")

    fun de(tipo: TipoPaso) = when (tipo) {
        TipoPaso.TRABAJO -> trabajo
        TipoPaso.DESCANSO -> descanso
        TipoPaso.CARDIO -> cardio
        TipoPaso.INFO -> acento
    }
}

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

fun Context.texto(t: String, sp: Float = 16f, color: Int = Colores.texto, negrita: Boolean = false): TextView =
    TextView(this).apply {
        text = t
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        setTextColor(color)
        if (negrita) typeface = Typeface.DEFAULT_BOLD
    }

fun fondoRedondeado(color: Int, radio: Float, bordeColor: Int? = null, bordeAncho: Int = 0) =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = radio
        if (bordeColor != null) setStroke(bordeAncho, bordeColor)
    }

fun Context.boton(
    t: String,
    fondo: Int = Colores.acento,
    color: Int = Color.parseColor("#14110F"),
    sp: Float = 18f,
    alTocar: () -> Unit,
): TextView = texto(t, sp, color, negrita = true).apply {
    gravity = Gravity.CENTER
    setPadding(dp(16), dp(16), dp(16), dp(16))
    background = fondoRedondeado(fondo, dp(14).toFloat())
    isClickable = true
    setOnClickListener { alTocar() }
}

fun Context.parametros(arriba: Int = 0, ancho: Int = LinearLayout.LayoutParams.MATCH_PARENT, peso: Float = 0f) =
    LinearLayout.LayoutParams(ancho, LinearLayout.LayoutParams.WRAP_CONTENT, peso).apply { topMargin = dp(arriba) }
