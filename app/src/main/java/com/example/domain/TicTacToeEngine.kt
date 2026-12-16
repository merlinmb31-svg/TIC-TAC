package com.example.domain

object TicTacToeEngine {
    const val BOARD_SIZE = 9
    const val GRID_DIMENSION = 3

    val WINNING_LINES: List<List<Int>> = listOf(
        // Horizontal
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        // Vertical
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        // Diagonal
        listOf(0, 4, 8),
        listOf(2, 4, 6)
    )

    fun createEmptyBoard(): List<Player?> = List(BOARD_SIZE) { null }

    fun evaluateOutcome(board: List<Player?>): GameOutcome {
        require(board.size == BOARD_SIZE) { "Board must contain exactly $BOARD_SIZE cells." }

        for (line in WINNING_LINES) {
            val first = board[line[0]]
            if (first != null && first == board[line[1]] && first == board[line[2]]) {
                return GameOutcome.Win(winner = first, winningLine = line)
            }
        }

        return if (board.none { it == null }) {
            GameOutcome.Draw
        } else {
            GameOutcome.InProgress
        }
    }

    fun isValidMove(board: List<Player?>, index: Int): Boolean {
        if (index !in 0 until BOARD_SIZE) return false
        if (board[index] != null) return false
        return evaluateOutcome(board) is GameOutcome.InProgress
    }

    fun applyMove(board: List<Player?>, index: Int, player: Player): List<Player?>? {
        if (!isValidMove(board, index)) return null
        return board.toMutableList().apply { this[index] = player }
    }
}
