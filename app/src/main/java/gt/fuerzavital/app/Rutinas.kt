package gt.fuerzavital.app

import kotlin.math.ceil

/** Tipo de paso: define colores en pantalla y cómo se anuncia. */
enum class TipoPaso { INFO, TRABAJO, DESCANSO, CARDIO }

/** Algo que la voz dice cuando quedan [restantes] segundos del paso. */
data class Aviso(val restantes: Int, val texto: String)

/** Un tramo con tiempo fijo de la rutina. La app avanza sola al terminar cada uno. */
data class Paso(
    val bloque: String,
    val titulo: String,
    val detalle: String,
    val segundos: Int,
    val tipo: TipoPaso,
    val voz: String,
    val avisos: List<Aviso> = emptyList(),
    val pitidos: Boolean = true,
)

/** Ejercicio de fuerza o de núcleo, hecho en series. */
data class Ejercicio(
    val nombre: String,
    val explicacion: String,
    val trabajo: Int = 40,
    val descanso: Int = 75,
    val porLado: Boolean = false,
    val lados: Pair<String, String> = "lado derecho" to "lado izquierdo",
    val cambioLado: String = "Cambia de lado.",
    val consejoPeso: String = "",
    /** Peso sugerido para empezar, en libras (vacío si no usa mancuernas). */
    val pesoLb: String = "",
)

/** Movimiento de movilidad o estiramiento: sin series ni descanso. */
data class Movimiento(
    val nombre: String,
    val explicacion: String,
    val segundos: Int,
    val porLado: Boolean = false,
    val avisos: List<Aviso> = emptyList(),
)

enum class Dia(val letra: String, val titulo: String, val resumen: String) {
    A("A", "Día A · Fuerza", "Sentadilla, press de pecho, remo, peso muerto rumano, paseo del granjero"),
    B("B", "Día B · Fuerza", "Zancada, press de hombros, remo en banca, puente de cadera, paseo de maleta"),
    C("C", "Día C · Cardio y movilidad", "Caminadora inclinada, elíptica, núcleo suave y estiramientos"),
}

object Rutinas {

    // ---------- Calentamiento y movilidad ----------

    private val movilidad = listOf(
        Movimiento(
            "Círculos de cadera",
            "Manos en la cintura, haz círculos amplios con la cadera. A la mitad cambias de dirección.",
            40, avisos = listOf(Aviso(20, "Cambia de dirección.")),
        ),
        Movimiento(
            "Balanceo de pierna",
            "Apóyate en la pared o en la banca y balancea la pierna hacia adelante y hacia atrás, sin forzar.",
            25, porLado = true,
        ),
        Movimiento(
            "Rodilla a la pared",
            "Pie a una cuarta de la pared. Lleva la rodilla hacia la pared sin despegar el talón del piso. Esto prepara tus rodillas y tobillos.",
            25, porLado = true,
        ),
        Movimiento(
            "Gato y camello",
            "En cuatro apoyos, redondea la espalda despacio y luego arquéala suave. Muévete lento, al ritmo de la respiración.",
            40,
        ),
        Movimiento(
            "Rotación de espalda alta",
            "En cuatro apoyos, pon una mano detrás de la cabeza y gira el codo hacia el techo, siguiéndolo con la mirada.",
            25, porLado = true,
        ),
        Movimiento(
            "Sentadilla sin peso",
            "Sentadillas lentas sin peso. Baja solo hasta donde estés cómodo, con las rodillas en la dirección de los pies.",
            40,
        ),
    )

    private val estiramientos = listOf(
        Movimiento(
            "Estiramiento de cuádriceps",
            "Apóyate en la pared, toma el tobillo y lleva el talón hacia el glúteo, con las rodillas juntas.",
            30, porLado = true,
        ),
        Movimiento(
            "Estiramiento de isquiotibiales",
            "Pon el talón sobre la banca con la pierna estirada e inclínate hacia adelante con la espalda recta.",
            30, porLado = true,
        ),
        Movimiento(
            "Flexor de cadera",
            "En posición de zancada, con la rodilla de atrás en el piso, empuja la cadera hacia adelante suavemente.",
            30, porLado = true,
        ),
        Movimiento(
            "Glúteo en figura cuatro",
            "Acostado boca arriba, cruza un tobillo sobre la rodilla contraria y jala esa pierna hacia el pecho.",
            30, porLado = true,
        ),
        Movimiento(
            "Pecho en el marco",
            "Apoya los antebrazos en el marco de una puerta o en una columna, da un paso adelante y abre el pecho.",
            30,
        ),
        Movimiento(
            "Postura del niño",
            "De rodillas, siéntate sobre los talones y estira los brazos al frente. Respira profundo y deja que la espalda se relaje.",
            40,
        ),
    )

    // ---------- Fuerza ----------

    private val fuerzaA = listOf(
        Ejercicio(
            "Sentadilla a la banca con mancuerna",
            "Sostén una mancuerna vertical pegada al pecho. Párate frente a la banca con los pies al ancho de los hombros. Baja llevando la cadera hacia atrás hasta tocar la banca con los glúteos, sin dejarte caer, y sube empujando el piso. Pecho arriba y rodillas en la dirección de los pies.",
            consejoPeso = "Usa un peso con el que podrías hacer dos o tres repeticiones más.",
            pesoLb = "una mancuerna de 20 a 30 libras",
        ),
        Ejercicio(
            "Press de pecho con mancuernas",
            "Acostado en la banca, con los pies firmes en el piso. Mancuernas a los lados del pecho y codos a unos cuarenta y cinco grados del cuerpo. Empuja hacia arriba hasta casi estirar los brazos y baja controlando, en dos segundos.",
            consejoPeso = "Escoge un peso con el que podrías hacer dos o tres repeticiones más.",
            pesoLb = "dos mancuernas de 15 a 25 libras",
        ),
        Ejercicio(
            "Remo con mancuerna a una mano",
            "Apoya la rodilla y la mano izquierdas en la banca, con la espalda recta como una mesa. Con la mano derecha jala la mancuerna hacia la cadera, como sacando una sierra, y baja despacio. No gires el tronco.",
            porLado = true, lados = "brazo derecho" to "brazo izquierdo",
            cambioLado = "Cambia: apoya la rodilla y la mano derechas y trabaja con el brazo izquierdo.",
            pesoLb = "una mancuerna de 20 a 30 libras",
        ),
        Ejercicio(
            "Peso muerto rumano con mancuernas",
            "De pie, una mancuerna en cada mano frente a los muslos y las rodillas un poco dobladas. Lleva la cadera hacia atrás, como cerrando una puerta con los glúteos. Las mancuernas bajan pegadas a las piernas hasta media espinilla, con la espalda recta. Sube apretando los glúteos. Es el movimiento para levantar a tu bebé del suelo.",
            consejoPeso = "Empieza con poco peso; aquí importa más la técnica que la carga.",
            pesoLb = "dos mancuernas de 15 a 20 libras",
        ),
        Ejercicio(
            "Paseo del granjero",
            "Toma una mancuerna pesada en cada mano, hombros abajo y atrás, abdomen firme. Camina con pasos cortos y controlados todo el tiempo, sin encorvarte.",
            pesoLb = "dos mancuernas de 25 a 35 libras",
        ),
    )

    private val fuerzaB = listOf(
        Ejercicio(
            "Zancada estática",
            "Da un paso largo hacia adelante con una mancuerna en cada mano. Baja la rodilla de atrás en línea recta hacia el piso y sube. El peso va en la pierna de adelante, con la rodilla alineada con el pie. Si pierdes el equilibrio, apóyate en la banca con una mano.",
            porLado = true, lados = "pierna derecha adelante" to "pierna izquierda adelante",
            cambioLado = "Cambia: ahora la pierna izquierda va adelante.",
            pesoLb = "dos mancuernas de 10 a 15 libras",
        ),
        Ejercicio(
            "Press de hombros sentado",
            "Sentado en la banca, con la espalda recta y el abdomen firme. Mancuernas a la altura de los hombros. Empuja hacia arriba sin arquear la espalda baja y baja controlando.",
            consejoPeso = "Usa un peso con el que podrías hacer dos o tres repeticiones más.",
            pesoLb = "dos mancuernas de 10 a 15 libras",
        ),
        Ejercicio(
            "Remo boca abajo en la banca",
            "Acuéstate boca abajo sobre la banca con una mancuerna colgando en cada mano. Jala las mancuernas hacia las costillas juntando los omóplatos, pausa un segundo y baja despacio. La banca protege tu espalda baja.",
            pesoLb = "dos mancuernas de 10 a 20 libras",
        ),
        Ejercicio(
            "Puente de cadera con espalda en la banca",
            "Siéntate en el piso con la parte alta de la espalda apoyada en el borde de la banca y una mancuerna sobre la cadera. Con los pies firmes, sube la cadera hasta formar una mesa, aprieta los glúteos un segundo y baja. Mentón hacia el pecho.",
            pesoLb = "una mancuerna de 25 a 35 libras",
        ),
        Ejercicio(
            "Paseo de maleta",
            "Una sola mancuerna en la mano, como una maleta. Camina erguido sin inclinarte hacia el peso. Es como cargar a tu bebé de un lado: el abdomen trabaja para que la espalda no se ladee.",
            porLado = true, lados = "mano derecha" to "mano izquierda",
            cambioLado = "Cambia la mancuerna a la mano izquierda.",
            pesoLb = "una mancuerna de 25 a 35 libras",
        ),
    )

    // ---------- Núcleo ----------

    private val birdDog = Ejercicio(
        "Bird dog",
        "En cuatro apoyos, estira el brazo derecho y la pierna izquierda al mismo tiempo, sostén dos segundos y regresa. Luego el otro lado. Espalda quieta, como si llevaras un vaso de agua encima.",
        trabajo = 30, descanso = 20,
    )
    private val planchaLateral = Ejercicio(
        "Plancha lateral",
        "Acostado de lado, apoya el antebrazo bajo el hombro y levanta la cadera formando una línea recta. Si cuesta mucho, apoya las rodillas.",
        trabajo = 20, descanso = 20, porLado = true,
    )
    private val curlUp = Ejercicio(
        "Curl up",
        "Acostado boca arriba, una pierna doblada y la otra estirada, manos bajo la espalda baja. Levanta un poco la cabeza y los hombros como un bloque, sostén cinco segundos y baja. No jales el cuello.",
        trabajo = 30, descanso = 20,
    )
    private val deadBug = Ejercicio(
        "Dead bug",
        "Boca arriba, brazos hacia el techo y rodillas dobladas en el aire. Baja despacio el brazo derecho y la pierna izquierda hacia el piso sin arquear la espalda, regresa y alterna.",
        trabajo = 30, descanso = 20,
    )

    // ---------- Construcción de la rutina ----------

    /** Segundos para que la voz termine de explicar: ~2.4 palabras por segundo, más margen. */
    fun segundosParaHablar(texto: String, margen: Int = 8): Int {
        val palabras = texto.split(Regex("\\s+")).count { it.isNotBlank() }
        return ceil(palabras / 2.4).toInt() + margen
    }

    fun construir(dia: Dia, series: Int): List<Paso> {
        val p = mutableListOf<Paso>()
        when (dia) {
            Dia.A, Dia.B -> {
                val fuerza = if (dia == Dia.A) fuerzaA else fuerzaB
                val nucleo = if (dia == Dia.A) listOf(birdDog, planchaLateral) else listOf(curlUp, deadBug)
                p += inicio(
                    dia,
                    "Día ${dia.letra}, fuerza. Son ${fuerza.size} ejercicios de $series series. " +
                        "Para hoy necesitas caminadora, banca plana, elíptica, espacio en el piso y mancuernas de " +
                        "${if (dia == Dia.A) "15 a 35" else "10 a 35"} libras. En la pantalla tienes el peso sugerido " +
                        "para cada ejercicio; empieza con el más bajo. Comenzamos con cinco minutos de caminadora."
                )
                p += caminadora("Calentamiento", 300, ritmo = "a paso ligero, a un ritmo que te permita hablar")
                p += movimientos("Movilidad", movilidad, "Ahora movilidad. Ve a la zona de la banca.")
                fuerza.forEachIndexed { i, e ->
                    p += ejercicio("Fuerza", e, i + 1, fuerza.size, series)
                    p += descansoEntre("Fuerza", 45, if (i + 1 < fuerza.size) fuerza[i + 1].nombre else "núcleo")
                }
                nucleo.forEachIndexed { i, e -> p += ejercicio("Núcleo", e, i + 1, nucleo.size, 2) }
                p += eliptica(360)
                p += movimientos("Estiramiento", estiramientos, "Terminamos con estiramientos. Respira lento.")
            }
            Dia.C -> {
                p += inicio(
                    dia,
                    "Día C, cardio y movilidad. Para hoy necesitas caminadora, elíptica, espacio en el piso, " +
                        "una pared y la banca para un estiramiento. No necesitas mancuernas. " +
                        "Empezamos con cinco minutos de caminadora."
                )
                p += caminadora("Calentamiento", 300, ritmo = "a paso ligero, sin inclinación")
                p += Paso(
                    "Cardio", "Caminadora inclinada", "15 minutos", 900, TipoPaso.CARDIO,
                    "Sube la inclinación entre cuatro y seis por ciento y camina a un ritmo en el que puedas hablar, pero con algo de esfuerzo. No te sostengas del pasamanos.",
                    avisos = listOf(
                        Aviso(600, "Llevas cinco minutos. Mantén el ritmo."),
                        Aviso(300, "Quedan cinco minutos."),
                        Aviso(60, "Último minuto. Prepárate para pasar a la elíptica."),
                    ),
                )
                p += eliptica(600)
                p += ejercicio("Núcleo", birdDog, 1, 2, 2)
                p += ejercicio("Núcleo", planchaLateral, 2, 2, 2)
                p += movimientos("Movilidad", movilidad, "Ahora movilidad.")
                p += movimientos("Estiramiento", estiramientos, "Terminamos con estiramientos. Respira lento.")
            }
        }
        p += Paso(
            "Final", "¡Terminaste!", "Buen trabajo", 10, TipoPaso.INFO,
            "Entrenamiento terminado. Excelente trabajo. Toma agua.", pitidos = false,
        )
        return p
    }

    private fun inicio(dia: Dia, texto: String) = Paso(
        "Inicio", "Equipo para hoy", equipo(dia).joinToString("\n") { "• $it" },
        maxOf(30, segundosParaHablar(texto, 6)), TipoPaso.INFO, texto, pitidos = true,
    )

    /** Equipo y pesos sugeridos del día, para la pantalla de inicio y el primer paso. */
    fun equipo(dia: Dia): List<String> = when (dia) {
        Dia.A, Dia.B -> {
            val fuerza = if (dia == Dia.A) fuerzaA else fuerzaB
            listOf("Caminadora y elíptica", "Banca plana", "Espacio en el piso (o colchoneta) y una pared") +
                fuerza.filter { it.pesoLb.isNotBlank() }.map { "${it.nombre}: ${it.pesoLb}" }
        }
        Dia.C -> listOf(
            "Caminadora y elíptica", "Espacio en el piso (o colchoneta) y una pared",
            "Banca plana (para estirar)", "Sin mancuernas",
        )
    }

    private val explicaciones: Map<String, String> by lazy {
        (fuerzaA + fuerzaB + listOf(birdDog, planchaLateral, curlUp, deadBug)).associate {
            it.nombre to (it.explicacion + if (it.pesoLb.isNotBlank()) "\n\nPeso sugerido: ${it.pesoLb}." else "")
        } + (movilidad + estiramientos).associate { it.nombre to it.explicacion } + mapOf(
            "Caminadora" to "Camina a paso ligero, a un ritmo que te permita hablar.",
            "Caminadora inclinada" to "Inclinación entre 4 y 6 %. Camina a un ritmo en el que puedas hablar, pero con algo de esfuerzo. No te sostengas del pasamanos.",
            "Elíptica" to "Ritmo moderado: puedes hablar, pero con algo de esfuerzo. Espalda erguida.",
        )
    }

    /** Explicación escrita de un ejercicio o movimiento, para el botón "Ver cómo se hace". */
    fun explicacion(nombre: String): String? = explicaciones[nombre]

    private fun caminadora(bloque: String, seg: Int, ritmo: String) = Paso(
        bloque, "Caminadora", "${seg / 60} minutos", seg, TipoPaso.CARDIO,
        "Caminadora $ritmo.",
        avisos = listOf(
            Aviso(seg / 2, "Mitad del calentamiento."),
            Aviso(30, "Últimos treinta segundos. Ve bajando la velocidad."),
        ),
    )

    private fun eliptica(seg: Int) = Paso(
        "Cardio", "Elíptica", "${seg / 60} minutos", seg, TipoPaso.CARDIO,
        "Elíptica a ritmo moderado: puedes hablar, pero con algo de esfuerzo. Espalda erguida.",
        avisos = listOf(
            Aviso(seg / 2, "Mitad. Si te sientes bien, sube un poco la resistencia."),
            Aviso(60, "Último minuto."),
        ),
    )

    private fun movimientos(bloque: String, lista: List<Movimiento>, introduccion: String): List<Paso> {
        val r = mutableListOf<Paso>()
        lista.forEachIndexed { i, m ->
            val pre = if (i == 0) "$introduccion " else ""
            if (m.porLado) {
                val voz = "$pre${m.nombre}, lado derecho. ${m.explicacion}"
                r += Paso(bloque, m.nombre, "Lado derecho", maxOf(m.segundos, segundosParaHablar(voz, 10)), TipoPaso.TRABAJO, voz, m.avisos)
                r += Paso(bloque, m.nombre, "Lado izquierdo", m.segundos, TipoPaso.TRABAJO, "Cambia de lado.", m.avisos)
            } else {
                val voz = "$pre${m.nombre}. ${m.explicacion}"
                r += Paso(bloque, m.nombre, "", maxOf(m.segundos, segundosParaHablar(voz, 10)), TipoPaso.TRABAJO, voz, m.avisos)
            }
        }
        return r
    }

    private fun ejercicio(bloque: String, e: Ejercicio, n: Int, total: Int, series: Int): List<Paso> {
        val r = mutableListOf<Paso>()
        val ladoTxt = if (e.porLado) " por lado" else ""
        val explicacion = ("Ejercicio $n de $total: ${e.nombre}. ${e.explicacion} " +
            "Son $series series de ${e.trabajo} segundos$ladoTxt. " +
            (if (e.pesoLb.isNotBlank()) "Peso sugerido: ${e.pesoLb}. " else "") + e.consejoPeso).trim()
        r += Paso(
            bloque, e.nombre,
            "Prepárate · ejercicio $n de $total" +
                if (e.pesoLb.isNotBlank()) "\n${e.pesoLb.replaceFirstChar { it.uppercase() }}" else "",
            segundosParaHablar(explicacion), TipoPaso.INFO, explicacion,
        )
        val mitad = if (e.trabajo >= 40) listOf(Aviso(e.trabajo / 2, "Mitad.")) else emptyList()
        for (s in 1..series) {
            val serie = "Serie $s de $series"
            if (e.porLado) {
                r += Paso(bloque, e.nombre, "$serie · ${e.lados.first}", e.trabajo, TipoPaso.TRABAJO,
                    "$serie, ${e.lados.first}. ¡Vamos!", mitad)
                r += Paso(bloque, "Cambio de lado", e.lados.second, 8, TipoPaso.DESCANSO, e.cambioLado, pitidos = true)
                r += Paso(bloque, e.nombre, "$serie · ${e.lados.second}", e.trabajo, TipoPaso.TRABAJO,
                    "${e.lados.second.replaceFirstChar { it.uppercase() }}. ¡Vamos!", mitad)
            } else {
                r += Paso(bloque, e.nombre, serie, e.trabajo, TipoPaso.TRABAJO, "$serie. ¡Vamos!", mitad)
            }
            if (s < series) {
                r += Paso(
                    bloque, "Descanso", "Sigue: serie ${s + 1} de $series", e.descanso, TipoPaso.DESCANSO,
                    "Descansa. Respira profundo.",
                    avisos = if (e.descanso >= 30) listOf(Aviso(10, "Prepárate.")) else emptyList(),
                )
            }
        }
        return r
    }

    private fun descansoEntre(bloque: String, seg: Int, siguiente: String) = Paso(
        bloque, "Descanso", "Sigue: $siguiente", seg, TipoPaso.DESCANSO,
        "Bien hecho. Descansa y prepara lo siguiente: $siguiente.",
    )

    fun duracionSegundos(pasos: List<Paso>) = pasos.sumOf { it.segundos }
}
