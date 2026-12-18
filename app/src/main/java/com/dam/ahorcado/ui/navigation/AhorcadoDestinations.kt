package com.dam.ahorcado.ui.navigation

// Rutas y nombres de los argumentos que se pasan entre pantallas
object AhorcadoDestinations {
    const val HOME = "inicio"
    const val SETTINGS = "ajustes"
    const val GAME = "juego/{jugador}/{categoria}/{dificultad}"
    const val RESULT = "resultado/{jugador}/{puntuacion}"

    const val ARG_PLAYER = "jugador"
    const val ARG_CATEGORY = "categoria"
    const val ARG_DIFFICULTY = "dificultad"
    const val ARG_SCORE = "puntuacion"

    fun gameRoute(player: String, category: String, difficulty: String): String {
        return "juego/$player/$category/$difficulty"
    }

    fun resultRoute(player: String, score: Int): String {
        return "resultado/$player/$score"
    }
}
