package gt.fuerzavital.app

/** Foto del entrenamiento en curso, que el servicio publica para la pantalla. */
data class Estado(
    val dia: Dia,
    val series: Int,
    val pasos: List<Paso>,
    val indice: Int,
    val restanteMs: Long,
    val pausado: Boolean,
    val terminado: Boolean,
    val avisoVoz: String? = null,
) {
    val paso: Paso get() = pasos[indice]
    val siguiente: Paso? get() = pasos.getOrNull(indice + 1)
    val restanteSeg: Int get() = ((restanteMs + 999) / 1000).toInt().coerceAtLeast(0)
    val restanteTotalSeg: Int
        get() = restanteSeg + pasos.drop(indice + 1).sumOf { it.segundos }
}

/** Canal simple entre el servicio y la pantalla (todo en el hilo principal). */
object EstadoEntrenamiento {
    var actual: Estado? = null
        private set
    private val oyentes = mutableSetOf<(Estado?) -> Unit>()

    fun publicar(e: Estado?) {
        actual = e
        oyentes.toList().forEach { it(e) }
    }

    fun escuchar(o: (Estado?) -> Unit) { oyentes += o; o(actual) }
    fun dejar(o: (Estado?) -> Unit) { oyentes -= o }

    val enCurso: Boolean get() = actual?.let { !it.terminado } ?: false
}

fun formatoTiempo(seg: Int): String = "%d:%02d".format(seg / 60, seg % 60)
