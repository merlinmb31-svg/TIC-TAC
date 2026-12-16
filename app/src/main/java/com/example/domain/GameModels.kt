package com.example.domain

enum class Player(val symbol: String) {
    X("X"),
    O("O");

    fun opponent(): Player = if (this == X) O else X
}

enum class GameMode {
    TWO_PLAYER,
    VS_AI
}

sealed interface GameOutcome {
    data object InProgress : GameOutcome
    data class Win(val winner: Player, val winningLine: List<Int>) : GameOutcome
    data object Draw : GameOutcome
}

data class ScoreBoard(
    val playerXWins: Int = 0,
    val playerOOrAiWins: Int = 0,
    val draws: Int = 0
) {
    val totalGames: Int
        get() = playerXWins + playerOOrAiWins + draws
}

data class UserSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
)
