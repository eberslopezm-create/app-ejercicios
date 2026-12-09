package gt.fuerzavital.app

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.hypot
import kotlin.math.min

/** Dibuja la figura de palitos y la mueve entre sus dos posiciones. */
class FiguraView(context: Context, private val figura: Figura) : View(context) {

    private var t = 0f
    private val p = FloatArray(26)

    private val cerca = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Colores.texto; style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val lejos = Paint(cerca).apply { color = Color.parseColor("#7F8A96") }
    private val objeto = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#5A6672") }
    private val pesa = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Colores.acento }

    private val animador = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1400
        repeatMode = ValueAnimator.REVERSE
        repeatCount = ValueAnimator.INFINITE
        interpolator = AccelerateDecelerateInterpolator()
        addUpdateListener { t = it.animatedValue as Float; invalidate() }
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); animador.start() }
    override fun onDetachedFromWindow() { animador.cancel(); super.onDetachedFromWindow() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = min(width / 130f, height / 100f)
        val ox = (width - 130f * s) / 2f
        val oy = (height - 100f * s) / 2f
        val a = figura.a.p
        val b = figura.b.p
        for (i in 0 until 26) {
            val v = a[i] + (b[i] - a[i]) * t
            p[i] = if (i % 2 == 0) ox + v * s else oy + v * s
        }
        fun x(i: Int) = p[i * 2]
        fun y(i: Int) = p[i * 2 + 1]
        val grosor = 2.6f * s
        cerca.strokeWidth = grosor
        lejos.strokeWidth = grosor
        objeto.strokeWidth = 1.6f * s

        // Suelo, banca y pared
        val suelo = oy + 94f * s
        canvas.drawLine(ox, suelo, ox + 130f * s, suelo, objeto)
        figura.banca?.let { bc ->
            val x1 = ox + bc[0] * s; val x2 = ox + bc[1] * s; val top = oy + bc[2] * s
            canvas.drawRect(x1, top, x2, top + 4f * s, objeto)
            canvas.drawLine(x1 + 3f * s, top, x1 + 3f * s, suelo, objeto)
            canvas.drawLine(x2 - 3f * s, top, x2 - 3f * s, suelo, objeto)
        }
        figura.pared?.let { px ->
            canvas.drawLine(ox + px * s, oy + 5f * s, ox + px * s, suelo, objeto)
        }

        fun linea(i: Int, j: Int, paint: Paint) = canvas.drawLine(x(i), y(i), x(j), y(j), paint)

        // Brazo y pierna del lado lejano (gris)
        linea(1, 5, lejos); linea(5, 6, lejos)
        linea(2, 10, lejos); linea(10, 11, lejos); linea(11, 12, lejos)

        // Tronco, con curva para gato y camello
        val curva = figura.a.curva + (figura.b.curva - figura.a.curva) * t
        val dx = x(1) - x(2); val dy = y(1) - y(2)
        val largo = hypot(dx, dy).coerceAtLeast(1f)
        val cx = (x(1) + x(2)) / 2f + dy / largo * curva * s
        val cy = (y(1) + y(2)) / 2f - dx / largo * curva * s
        canvas.drawPath(Path().apply { moveTo(x(2), y(2)); quadTo(cx, cy, x(1), y(1)) }, cerca)

        // Pierna y brazo cercanos (blanco)
        linea(2, 7, cerca); linea(7, 8, cerca); linea(8, 9, cerca)
        linea(1, 3, cerca); linea(3, 4, cerca)

        // Cabeza
        canvas.drawCircle(x(0), y(0), 5.5f * s, cerca)

        // Mancuernas (1 = mano cercana, 2 = lejana, 3 = ambas)
        val r = 3.6f * s
        if (figura.mancuernas == 1 || figura.mancuernas == 3) canvas.drawCircle(x(4), y(4), r, pesa)
        if (figura.mancuernas == 2 || figura.mancuernas == 3) canvas.drawCircle(x(6), y(6), r, pesa)
    }
}
