package gt.fuerzavital.app

// Archivo generado por figuras/figuras.py — no editar a mano.

/** Puntos (x, y) de una figura en un lienzo de 130 x 100: cabeza, cuello, cadera,
 *  codo y mano cercanos, codo y mano lejanos, rodilla/tobillo/punta cercanos y lejanos. */
class Cuadro(val p: FloatArray, val curva: Float)

class Figura(val a: Cuadro, val b: Cuadro, val banca: FloatArray?, val pared: Float?, val mancuernas: Int)

object Figuras {
    private val datos: Map<String, Figura> = mapOf(
        "Sentadilla a la banca con mancuerna" to Figura(
            Cuadro(floatArrayOf(70.0f, 22.5f, 70.0f, 30.5f, 70.0f, 55.5f, 69.2f, 47.5f, 76.0f, 33.0f, 69.2f, 47.5f, 76.0f, 33.0f, 75.8f, 73.6f, 71.0f, 92.0f, 77.0f, 92.0f, 74.8f, 73.9f, 69.0f, 92.0f, 75.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(75.5f, 44.0f, 71.2f, 50.8f, 58.0f, 72.0f, 73.5f, 67.6f, 80.0f, 53.0f, 73.5f, 67.6f, 80.0f, 53.0f, 76.9f, 73.9f, 71.0f, 92.0f, 77.0f, 92.0f, 76.8f, 74.7f, 69.0f, 92.0f, 75.0f, 92.0f), 0f),
            floatArrayOf(30f, 58f, 74f), null, 1,
        ),
        "Press de pecho con mancuernas" to Figura(
            Cuadro(floatArrayOf(83.0f, 67.0f, 75.0f, 67.0f, 50.0f, 67.0f, 91.9f, 68.7f, 80.0f, 58.0f, 92.0f, 65.8f, 78.0f, 58.0f, 32.0f, 73.0f, 33.0f, 92.0f, 39.0f, 92.0f, 32.0f, 73.0f, 31.0f, 92.0f, 37.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(83.0f, 67.0f, 75.0f, 67.0f, 50.0f, 67.0f, 77.9f, 50.3f, 80.0f, 34.0f, 76.9f, 50.1f, 78.0f, 34.0f, 32.0f, 73.0f, 33.0f, 92.0f, 39.0f, 92.0f, 32.0f, 73.0f, 31.0f, 92.0f, 37.0f, 92.0f), 0f),
            floatArrayOf(40f, 102f, 72f), null, 3,
        ),
        "Remo con mancuerna a una mano" to Figura(
            Cuadro(floatArrayOf(87.9f, 52.1f, 79.9f, 52.8f, 55.0f, 55.0f, 82.6f, 69.6f, 86.0f, 86.0f, 69.2f, 66.0f, 84.0f, 72.0f, 59.9f, 73.4f, 64.0f, 92.0f, 70.0f, 92.0f, 55.9f, 74.0f, 37.0f, 72.0f, 31.0f, 72.0f), 0f),
            Cuadro(floatArrayOf(87.9f, 52.1f, 79.9f, 52.8f, 55.0f, 55.0f, 65.0f, 44.6f, 72.0f, 59.0f, 69.2f, 66.0f, 84.0f, 72.0f, 59.9f, 73.4f, 64.0f, 92.0f, 70.0f, 92.0f, 55.9f, 74.0f, 37.0f, 72.0f, 31.0f, 72.0f), 0f),
            floatArrayOf(34f, 96f, 72f), null, 1,
        ),
        "Peso muerto rumano con mancuernas" to Figura(
            Cuadro(floatArrayOf(66.0f, 22.5f, 66.0f, 30.5f, 66.0f, 55.5f, 66.6f, 47.5f, 68.0f, 65.0f, 65.6f, 47.5f, 66.0f, 65.0f, 71.8f, 73.6f, 67.0f, 92.0f, 73.0f, 92.0f, 70.8f, 73.9f, 65.0f, 92.0f, 71.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(87.6f, 45.6f, 80.2f, 48.6f, 57.0f, 58.0f, 79.6f, 65.6f, 84.0f, 81.0f, 78.0f, 65.5f, 82.0f, 81.0f, 68.6f, 73.1f, 67.0f, 92.0f, 73.0f, 92.0f, 68.3f, 73.3f, 65.0f, 92.0f, 71.0f, 92.0f), 0f),
            null, null, 3,
        ),
        "Paseo del granjero" to Figura(
            Cuadro(floatArrayOf(68.0f, 23.5f, 68.0f, 31.5f, 68.0f, 56.5f, 68.6f, 48.5f, 70.0f, 66.0f, 66.6f, 48.4f, 66.0f, 66.0f, 77.4f, 73.0f, 78.0f, 92.0f, 84.0f, 92.0f, 67.4f, 75.5f, 58.0f, 92.0f, 64.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(68.0f, 23.5f, 68.0f, 31.5f, 68.0f, 56.5f, 68.6f, 48.5f, 70.0f, 66.0f, 66.6f, 48.4f, 66.0f, 66.0f, 67.4f, 75.5f, 58.0f, 92.0f, 64.0f, 92.0f, 77.4f, 73.0f, 78.0f, 92.0f, 84.0f, 92.0f), 0f),
            null, null, 3,
        ),
        "Zancada estática" to Figura(
            Cuadro(floatArrayOf(66.0f, 23.0f, 66.0f, 31.0f, 66.0f, 56.0f, 66.1f, 48.0f, 67.0f, 66.0f, 65.1f, 48.0f, 65.0f, 66.0f, 74.9f, 72.8f, 84.0f, 92.0f, 90.0f, 92.0f, 57.9f, 73.2f, 46.0f, 88.0f, 51.2f, 91.0f), 0f),
            Cuadro(floatArrayOf(64.0f, 37.0f, 64.0f, 45.0f, 64.0f, 70.0f, 57.7f, 60.8f, 65.0f, 75.0f, 56.6f, 60.3f, 63.0f, 75.0f, 82.8f, 73.0f, 84.0f, 92.0f, 90.0f, 92.0f, 61.0f, 88.8f, 42.0f, 88.0f, 47.2f, 91.0f), 0f),
            null, null, 3,
        ),
        "Press de hombros sentado" to Figura(
            Cuadro(floatArrayOf(60.0f, 37.0f, 60.0f, 45.0f, 60.0f, 70.0f, 76.8f, 47.8f, 66.0f, 36.0f, 77.0f, 45.3f, 64.0f, 36.0f, 78.4f, 74.6f, 86.0f, 92.0f, 92.0f, 92.0f, 78.6f, 73.8f, 84.0f, 92.0f, 90.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(60.0f, 37.0f, 60.0f, 45.0f, 60.0f, 70.0f, 65.3f, 28.8f, 63.0f, 13.0f, 64.5f, 28.6f, 61.0f, 13.0f, 78.4f, 74.6f, 86.0f, 92.0f, 92.0f, 92.0f, 78.6f, 73.8f, 84.0f, 92.0f, 90.0f, 92.0f), 0f),
            floatArrayOf(36f, 82f, 74f), null, 3,
        ),
        "Remo boca abajo en la banca" to Figura(
            Cuadro(floatArrayOf(86.9f, 60.6f, 79.0f, 62.0f, 54.0f, 62.0f, 75.3f, 78.6f, 84.0f, 92.0f, 73.9f, 78.2f, 82.0f, 92.0f, 41.6f, 76.4f, 28.0f, 91.0f, 28.0f, 97.0f, 41.1f, 76.0f, 26.0f, 91.0f, 26.0f, 97.0f), 0f),
            Cuadro(floatArrayOf(86.9f, 60.6f, 79.0f, 62.0f, 54.0f, 62.0f, 62.0f, 61.2f, 76.0f, 69.0f, 62.5f, 57.9f, 74.0f, 69.0f, 41.6f, 76.4f, 28.0f, 91.0f, 28.0f, 97.0f, 41.1f, 76.0f, 26.0f, 91.0f, 26.0f, 97.0f), 0f),
            floatArrayOf(34f, 100f, 67f), null, 3,
        ),
        "Puente de cadera con espalda en la banca" to Figura(
            Cuadro(floatArrayOf(36.7f, 67.4f, 43.3f, 71.9f, 64.0f, 86.0f, 59.5f, 66.6f, 64.0f, 82.0f, 59.5f, 66.6f, 64.0f, 82.0f, 79.0f, 74.3f, 86.0f, 92.0f, 92.0f, 92.0f, 78.6f, 73.8f, 84.0f, 92.0f, 90.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(35.0f, 72.0f, 43.0f, 72.0f, 68.0f, 72.0f, 54.5f, 59.5f, 68.0f, 68.0f, 54.5f, 59.5f, 68.0f, 68.0f, 87.0f, 73.0f, 86.0f, 92.0f, 92.0f, 92.0f, 87.0f, 73.2f, 84.0f, 92.0f, 90.0f, 92.0f), 0f),
            floatArrayOf(10f, 44f, 74f), null, 1,
        ),
        "Paseo de maleta" to Figura(
            Cuadro(floatArrayOf(68.0f, 23.5f, 68.0f, 31.5f, 68.0f, 56.5f, 68.6f, 48.5f, 70.0f, 66.0f, 66.6f, 48.4f, 66.0f, 66.0f, 77.4f, 73.0f, 78.0f, 92.0f, 84.0f, 92.0f, 67.4f, 75.5f, 58.0f, 92.0f, 64.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(68.0f, 23.5f, 68.0f, 31.5f, 68.0f, 56.5f, 68.6f, 48.5f, 70.0f, 66.0f, 66.6f, 48.4f, 66.0f, 66.0f, 67.4f, 75.5f, 58.0f, 92.0f, 64.0f, 92.0f, 77.4f, 73.0f, 78.0f, 92.0f, 84.0f, 92.0f), 0f),
            null, null, 1,
        ),
        "Bird dog" to Figura(
            Cuadro(floatArrayOf(83.9f, 57.5f, 76.1f, 59.5f, 52.0f, 66.0f, 79.3f, 76.2f, 83.0f, 92.0f, 77.0f, 76.5f, 81.0f, 92.0f, 49.6f, 84.8f, 32.0f, 92.0f, 26.0f, 92.0f, 47.4f, 84.4f, 30.0f, 92.0f, 24.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(83.9f, 57.5f, 76.1f, 59.5f, 52.0f, 66.0f, 93.0f, 57.6f, 116.0f, 56.0f, 77.0f, 76.5f, 81.0f, 92.0f, 49.6f, 84.8f, 32.0f, 92.0f, 26.0f, 92.0f, 33.7f, 60.8f, 15.0f, 64.0f, 9.0f, 64.0f), 0f),
            null, null, 0,
        ),
        "Plancha lateral" to Figura(
            Cuadro(floatArrayOf(75.7f, 80.7f, 68.0f, 82.9f, 44.0f, 90.0f, 79.0f, 92.0f, 90.0f, 92.0f, 53.6f, 73.9f, 46.0f, 88.0f, 25.8f, 84.4f, 8.0f, 91.0f, 8.0f, 85.0f, 25.0f, 90.1f, 6.0f, 91.0f, 6.0f, 85.0f), 0f),
            Cuadro(floatArrayOf(77.5f, 79.1f, 69.6f, 80.5f, 45.0f, 85.0f, 79.0f, 92.0f, 90.0f, 92.0f, 56.4f, 69.8f, 46.0f, 82.0f, 26.0f, 84.9f, 8.0f, 91.0f, 8.0f, 85.0f, 26.2f, 87.5f, 6.0f, 91.0f, 6.0f, 85.0f), 0f),
            null, null, 0,
        ),
        "Curl up" to Figura(
            Cuadro(floatArrayOf(83.0f, 90.0f, 75.0f, 90.0f, 50.0f, 90.0f, 63.2f, 77.7f, 56.0f, 92.0f, 62.5f, 78.5f, 54.0f, 92.0f, 31.5f, 85.7f, 13.0f, 90.0f, 13.0f, 84.0f, 39.2f, 74.4f, 32.0f, 92.0f, 26.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(82.1f, 82.3f, 74.3f, 84.1f, 50.0f, 90.0f, 59.2f, 76.3f, 56.0f, 92.0f, 59.0f, 76.8f, 54.0f, 92.0f, 31.5f, 85.7f, 13.0f, 90.0f, 13.0f, 84.0f, 39.2f, 74.4f, 32.0f, 92.0f, 26.0f, 92.0f), 0f),
            null, null, 0,
        ),
        "Dead bug" to Figura(
            Cuadro(floatArrayOf(93.0f, 90.0f, 85.0f, 90.0f, 60.0f, 90.0f, 87.9f, 73.2f, 90.0f, 56.0f, 86.9f, 73.1f, 88.0f, 56.0f, 61.0f, 71.0f, 42.0f, 72.0f, 42.0f, 66.0f, 59.0f, 71.0f, 40.0f, 72.0f, 40.0f, 66.0f), 0f),
            Cuadro(floatArrayOf(93.0f, 90.0f, 85.0f, 90.0f, 60.0f, 90.0f, 101.8f, 87.6f, 118.0f, 86.0f, 86.9f, 73.1f, 88.0f, 56.0f, 61.0f, 71.0f, 42.0f, 72.0f, 42.0f, 66.0f, 42.6f, 82.3f, 24.0f, 86.0f, 18.0f, 86.0f), 0f),
            null, null, 0,
        ),
        "Círculos de cadera" to Figura(
            Cuadro(floatArrayOf(77.6f, 23.3f, 76.5f, 31.2f, 73.0f, 56.0f, 63.4f, 42.2f, 73.0f, 55.0f, 62.8f, 41.3f, 71.0f, 55.0f, 76.7f, 74.6f, 69.0f, 92.0f, 75.0f, 92.0f, 75.2f, 74.9f, 67.0f, 92.0f, 73.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(58.4f, 24.3f, 59.5f, 32.2f, 63.0f, 57.0f, 50.2f, 46.4f, 63.0f, 56.0f, 48.9f, 45.5f, 61.0f, 56.0f, 72.7f, 73.4f, 69.0f, 92.0f, 75.0f, 92.0f, 72.1f, 73.7f, 67.0f, 92.0f, 73.0f, 92.0f), 0f),
            null, null, 0,
        ),
        "Balanceo de pierna" to Figura(
            Cuadro(floatArrayOf(68.0f, 22.5f, 68.0f, 30.5f, 68.0f, 55.5f, 80.2f, 42.4f, 96.0f, 40.0f, 66.9f, 47.5f, 66.0f, 83.0f, 87.0f, 56.7f, 92.0f, 75.0f, 98.0f, 75.0f, 72.8f, 73.9f, 67.0f, 92.0f, 73.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(68.0f, 22.5f, 68.0f, 30.5f, 68.0f, 55.5f, 80.2f, 42.4f, 96.0f, 40.0f, 66.9f, 47.5f, 66.0f, 83.0f, 64.1f, 74.1f, 46.0f, 80.0f, 52.0f, 80.0f, 72.8f, 73.9f, 67.0f, 92.0f, 73.0f, 92.0f), 0f),
            null, 98f, 0,
        ),
        "Rodilla a la pared" to Figura(
            Cuadro(floatArrayOf(74.0f, 29.0f, 74.0f, 37.0f, 74.0f, 62.0f, 84.4f, 50.4f, 98.0f, 42.0f, 83.6f, 51.0f, 98.0f, 44.0f, 89.5f, 73.1f, 88.0f, 92.0f, 94.0f, 92.0f, 69.0f, 80.3f, 54.0f, 92.0f, 59.2f, 95.0f), 0f),
            Cuadro(floatArrayOf(79.0f, 32.0f, 79.0f, 40.0f, 79.0f, 65.0f, 88.0f, 54.5f, 98.0f, 42.0f, 86.6f, 55.2f, 98.0f, 44.0f, 98.0f, 76.0f, 88.0f, 92.0f, 94.0f, 92.0f, 72.7f, 82.9f, 56.0f, 92.0f, 61.2f, 95.0f), 0f),
            null, 100f, 0,
        ),
        "Gato y camello" to Figura(
            Cuadro(floatArrayOf(83.1f, 63.5f, 76.1f, 59.5f, 52.0f, 66.0f, 79.3f, 76.2f, 83.0f, 92.0f, 77.0f, 76.5f, 81.0f, 92.0f, 49.6f, 84.8f, 32.0f, 92.0f, 26.0f, 92.0f, 47.4f, 84.4f, 30.0f, 92.0f, 24.0f, 92.0f), -7f),
            Cuadro(floatArrayOf(80.1f, 52.6f, 76.1f, 59.5f, 52.0f, 66.0f, 79.3f, 76.2f, 83.0f, 92.0f, 77.0f, 76.5f, 81.0f, 92.0f, 49.6f, 84.8f, 32.0f, 92.0f, 26.0f, 92.0f, 47.4f, 84.4f, 30.0f, 92.0f, 24.0f, 92.0f), 6f),
            null, null, 0,
        ),
        "Rotación de espalda alta" to Figura(
            Cuadro(floatArrayOf(83.9f, 57.5f, 76.1f, 59.5f, 52.0f, 66.0f, 89.9f, 69.5f, 86.0f, 54.0f, 77.0f, 76.5f, 81.0f, 92.0f, 49.6f, 84.8f, 32.0f, 92.0f, 26.0f, 92.0f, 47.4f, 84.4f, 30.0f, 92.0f, 24.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(83.9f, 57.5f, 76.1f, 59.5f, 52.0f, 66.0f, 69.2f, 44.0f, 84.0f, 50.0f, 77.0f, 76.5f, 81.0f, 92.0f, 49.6f, 84.8f, 32.0f, 92.0f, 26.0f, 92.0f, 47.4f, 84.4f, 30.0f, 92.0f, 24.0f, 92.0f), 0f),
            null, null, 0,
        ),
        "Sentadilla sin peso" to Figura(
            Cuadro(floatArrayOf(70.0f, 22.5f, 70.0f, 30.5f, 70.0f, 55.5f, 82.0f, 42.5f, 92.0f, 30.0f, 81.2f, 43.3f, 90.0f, 30.0f, 75.8f, 73.6f, 71.0f, 92.0f, 77.0f, 92.0f, 74.8f, 73.9f, 69.0f, 92.0f, 75.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(75.5f, 44.0f, 71.2f, 50.8f, 58.0f, 72.0f, 85.5f, 60.1f, 96.0f, 48.0f, 84.8f, 61.1f, 94.0f, 48.0f, 76.9f, 73.9f, 71.0f, 92.0f, 77.0f, 92.0f, 76.8f, 74.7f, 69.0f, 92.0f, 75.0f, 92.0f), 0f),
            null, null, 0,
        ),
        "Estiramiento de cuádriceps" to Figura(
            Cuadro(floatArrayOf(66.0f, 22.5f, 66.0f, 30.5f, 66.0f, 55.5f, 61.9f, 47.0f, 58.0f, 66.0f, 80.8f, 38.9f, 96.0f, 34.0f, 67.0f, 75.0f, 58.0f, 64.0f, 58.0f, 58.0f, 70.8f, 73.9f, 65.0f, 92.0f, 71.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(66.0f, 22.5f, 66.0f, 30.5f, 66.0f, 55.5f, 61.1f, 46.8f, 57.0f, 63.0f, 80.8f, 38.9f, 96.0f, 34.0f, 66.0f, 76.0f, 57.0f, 61.0f, 57.0f, 55.0f, 70.8f, 73.9f, 65.0f, 92.0f, 71.0f, 92.0f), 0f),
            null, 98f, 0,
        ),
        "Estiramiento de isquiotibiales" to Figura(
            Cuadro(floatArrayOf(58.3f, 22.1f, 57.7f, 30.1f, 56.0f, 55.0f, 61.2f, 46.7f, 66.0f, 66.0f, 60.3f, 46.9f, 64.0f, 66.0f, 73.7f, 61.9f, 92.0f, 70.0f, 92.0f, 64.0f, 60.8f, 73.4f, 57.0f, 92.0f, 63.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(79.3f, 32.7f, 73.7f, 38.3f, 56.0f, 56.0f, 70.6f, 55.0f, 80.0f, 68.0f, 69.1f, 54.7f, 78.0f, 68.0f, 73.9f, 62.5f, 92.0f, 70.0f, 92.0f, 64.0f, 62.6f, 73.8f, 57.0f, 92.0f, 63.0f, 92.0f), 0f),
            floatArrayOf(84f, 112f, 72f), null, 0,
        ),
        "Flexor de cadera" to Figura(
            Cuadro(floatArrayOf(64.0f, 39.0f, 64.0f, 47.0f, 64.0f, 72.0f, 71.2f, 62.4f, 84.0f, 72.0f, 68.5f, 63.4f, 82.0f, 72.0f, 86.0f, 74.0f, 86.0f, 92.0f, 92.0f, 92.0f, 52.0f, 92.0f, 34.0f, 92.0f, 28.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(70.0f, 41.0f, 70.0f, 49.0f, 70.0f, 74.0f, 71.2f, 66.0f, 86.0f, 72.0f, 69.2f, 66.0f, 84.0f, 72.0f, 88.0f, 74.0f, 86.0f, 92.0f, 92.0f, 92.0f, 52.0f, 92.0f, 34.0f, 92.0f, 28.0f, 92.0f), 0f),
            null, null, 0,
        ),
        "Glúteo en figura cuatro" to Figura(
            Cuadro(floatArrayOf(39.0f, 90.0f, 47.0f, 90.0f, 72.0f, 90.0f, 62.8f, 83.7f, 80.0f, 76.0f, 62.8f, 83.7f, 80.0f, 76.0f, 92.0f, 70.0f, 80.0f, 72.0f, 80.0f, 66.0f, 82.0f, 74.0f, 96.0f, 74.0f, 96.0f, 68.0f), 0f),
            Cuadro(floatArrayOf(39.0f, 90.0f, 47.0f, 90.0f, 72.0f, 90.0f, 62.3f, 82.6f, 78.0f, 74.0f, 62.3f, 82.6f, 78.0f, 74.0f, 90.0f, 66.0f, 78.0f, 69.0f, 78.0f, 63.0f, 79.0f, 70.0f, 92.0f, 70.0f, 92.0f, 64.0f), 0f),
            null, null, 0,
        ),
        "Pecho en el marco" to Figura(
            Cuadro(floatArrayOf(66.0f, 23.5f, 66.0f, 31.5f, 66.0f, 56.5f, 49.0f, 32.4f, 56.0f, 18.0f, 65.6f, 48.5f, 66.0f, 83.0f, 75.0f, 73.2f, 72.0f, 92.0f, 78.0f, 92.0f, 69.0f, 75.3f, 60.0f, 92.0f, 66.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(73.3f, 24.1f, 72.7f, 32.1f, 71.0f, 57.0f, 55.9f, 34.0f, 56.0f, 18.0f, 71.4f, 49.0f, 70.0f, 83.0f, 80.9f, 73.2f, 78.0f, 92.0f, 84.0f, 92.0f, 70.2f, 76.0f, 60.0f, 92.0f, 66.0f, 92.0f), 0f),
            null, 54f, 0,
        ),
        "Postura del niño" to Figura(
            Cuadro(floatArrayOf(87.7f, 81.5f, 80.7f, 85.5f, 56.0f, 82.0f, 97.4f, 82.1f, 110.0f, 92.0f, 97.0f, 80.4f, 108.0f, 92.0f, 72.0f, 92.0f, 52.0f, 92.0f, 46.0f, 92.0f, 70.0f, 92.0f, 50.0f, 92.0f, 44.0f, 92.0f), 0f),
            Cuadro(floatArrayOf(86.3f, 84.7f, 78.8f, 87.4f, 54.0f, 84.0f, 95.7f, 89.3f, 112.0f, 92.0f, 95.6f, 85.0f, 110.0f, 92.0f, 72.0f, 92.0f, 52.0f, 92.0f, 46.0f, 92.0f, 70.0f, 92.0f, 50.0f, 92.0f, 44.0f, 92.0f), 0f),
            null, null, 0,
        ),
    )

    fun de(nombre: String): Figura? = datos[nombre]
}
