# Fuerza Vital

App Android personal de entrenamiento guiado por voz. La voz explica cada ejercicio por los audífonos y baja el volumen de la música (Spotify u otra) mientras habla. La rutina avanza por tiempos definidos, incluidos los descansos, y se controla desde la pantalla bloqueada (anterior, pausa, siguiente).

**Descargar la última versión:** https://github.com/eberslopezm-create/app-ejercicios/releases/latest/download/FuerzaVital.apk

## Rutinas
- **Día A** (fuerza): sentadilla a la banca, press de pecho, remo a una mano, peso muerto rumano, paseo del granjero + bird dog y plancha lateral.
- **Día B** (fuerza): zancada estática, press de hombros sentado, remo boca abajo en banca, puente de cadera, paseo de maleta + curl up y dead bug.
- **Día C** (opcional): caminadora inclinada, elíptica, núcleo suave, movilidad y estiramientos.
- Semanas 1 y 2: 2 series. Desde la semana 3: 3 series.

Equipo: banca plana, mancuernas, caminadora y elíptica.

## Dónde cambiar cosas
- Ejercicios, explicaciones y tiempos: `app/src/main/java/gt/fuerzavital/app/Rutinas.kt`
- Voz, temporizador y controles de pantalla bloqueada: `EntrenamientoService.kt`

Cada cambio en `main` compila el APK en GitHub Actions y lo publica en *Releases*.

## Figuras de los ejercicios
Las figuras animadas del botón "Ver cómo se hace" se definen en `herramientas/figuras.py`
(posiciones de cada ejercicio). Para regenerarlas:
`python3 herramientas/figuras.py kotlin app/src/main/java/gt/fuerzavital/app/Figuras.kt`
