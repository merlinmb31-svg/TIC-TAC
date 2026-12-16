package com.example.domain

import kotlin.math.max
import kotlin.math.min

/**
 * Unbeatable Tic-Tac-Toe AI powered by the Minimax algorithm with alpha-beta pruning
 * and depth-adjusted scoring so the AI favors the fastest win and delays any loss.
 */
object MinimaxAi {

    fun findBestMove(board: List<Player?>, aiPlayer: Player = Player.O): Int? {
        if (TicTacToeEngine.evaluateOutcome(board) !is GameOutcome.InProgress) {
            return null
        }

        val mutableBoard = board.toMutableList()
        var bestScore = Int.MIN_VALUE
        var bestMove: Int? = null

        // Evaluate center first, then corners, then edges for strong pruning and natural play
        val moveOrder = listOf(4, 0, 2, 6, 8, 1, 3, 5, 7)

        for (index in moveOrder) {
            if (mutableBoard[index] == null) {
                mutableBoard[index] = aiPlayer
                val score = minimax(
                    board = mutableBoard,
                    depth = 0,
                    isMaximizing = false,
                    aiPlayer = aiPlayer,
                    humanPlayer = aiPlayer.opponent(),
                    alpha = Int.MIN_VALUE,
                    beta = Int.MAX_VALUE
                )
                mutableBoard[index] = null

                if (score > bestScore) {
                    bestScore = score
                    bestMove = index
                }
            }
        }

        return bestMove
    }

    private fun minimax(
        board: MutableList<Player?>,
        depth: Int,
        isMaximizing: Boolean,
        aiPlayer: Player,
        humanPlayer: Player,
        alpha: Int,
        beta: Int
    ): Int {
        when (val outcome = TicTacToeEngine.evaluateOutcome(board)) {
            is GameOutcome.Win -> {
                return if (outcome.winner == aiPlayer) 10 - depth else depth - 10
            }
            GameOutcome.Draw -> return 0
            GameOutcome.InProgress -> Unit
        }

        var currentAlpha = alpha
        var currentBeta = beta

        if (isMaximizing) {
            var bestScore = Int.MIN_VALUE
            for (i in 0 until TicTacToeEngine.BOARD_SIZE) {
                if (board[i] == null) {
                    board[i] = aiPlayer
                    val score = minimax(
                        board = board,
                        depth = depth + 1,
                        isMaximizing = false,
                        aiPlayer = aiPlayer,
                        humanPlayer = humanPlayer,
                        alpha = currentAlpha,
                        beta = currentBeta
                    )
                    board[i] = null
                    bestScore = max(bestScore, score)
                    currentAlpha = max(currentAlpha, bestScore)
                    if (currentBeta <= currentAlpha) break
                }
            }
            return bestScore
        } else {
            var bestScore = Int.MAX_VALUE
            for (i in 0 until TicTacToeEngine.BOARD_SIZE) {
                if (board[i] == null) {
                    board[i] = humanPlayer
                    val score = minimax(
                        board = board,
                        depth = depth + 1,
                        isMaximizing = true,
                        aiPlayer = aiPlayer,
                        humanPlayer = humanPlayer,
                        alpha = currentAlpha,
                        beta = currentBeta
                    )
                    board[i] = null
                    bestScore = min(bestScore, score)
                    currentBeta = min(currentBeta, bestScore)
                    if (currentBeta <= currentAlpha) break
                }
            }
            return bestScore
        }
    }
}
