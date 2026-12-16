package com.example

import com.example.domain.GameOutcome
import com.example.domain.MinimaxAi
import com.example.domain.Player
import com.example.domain.TicTacToeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TicTacToeEngineAndAiTest {

    @Test
    fun `detects all horizontal vertical and diagonal wins for X and O`() {
        for (player in listOf(Player.X, Player.O)) {
            for (line in TicTacToeEngine.WINNING_LINES) {
                val board = MutableList<Player?>(9) { null }
                line.forEach { board[it] = player }

                val outcome = TicTacToeEngine.evaluateOutcome(board)
                assertTrue("Expected Win for $player on line $line", outcome is GameOutcome.Win)
                val win = outcome as GameOutcome.Win
                assertEquals(player, win.winner)
                assertEquals(line, win.winningLine)
            }
        }
    }

    @Test
    fun `detects draw when board is full with no winner`() {
        val drawBoard = listOf(
            Player.X, Player.O, Player.X,
            Player.X, Player.O, Player.O,
            Player.O, Player.X, Player.X
        )
        assertEquals(GameOutcome.Draw, TicTacToeEngine.evaluateOutcome(drawBoard))
    }

    @Test
    fun `prevents selecting occupied cells and moves after game over`() {
        var board = TicTacToeEngine.createEmptyBoard()
        board = TicTacToeEngine.applyMove(board, 0, Player.X)!!

        // Occupied cell cannot be selected again
        assertFalse(TicTacToeEngine.isValidMove(board, 0))
        assertNull(TicTacToeEngine.applyMove(board, 0, Player.O))

        // Complete a winning line for X: 0, 1, 2
        board = TicTacToeEngine.applyMove(board, 3, Player.O)!!
        board = TicTacToeEngine.applyMove(board, 1, Player.X)!!
        board = TicTacToeEngine.applyMove(board, 4, Player.O)!!
        board = TicTacToeEngine.applyMove(board, 2, Player.X)!!

        assertTrue(TicTacToeEngine.evaluateOutcome(board) is GameOutcome.Win)

        // No moves allowed on remaining empty cells once game has ended
        for (index in 5..8) {
            assertFalse("Move $index should be invalid after game ends", TicTacToeEngine.isValidMove(board, index))
            assertNull(TicTacToeEngine.applyMove(board, index, Player.O))
        }
        assertNull(MinimaxAi.findBestMove(board, Player.O))
    }

    @Test
    fun `minimax AI takes immediate winning move and blocks immediate loss`() {
        // AI (O) can win immediately at index 2
        val winOpportunity = listOf(
            Player.O, Player.O, null,
            Player.X, Player.X, null,
            null, null, Player.X
        )
        assertEquals(2, MinimaxAi.findBestMove(winOpportunity, Player.O))

        // Human (X) threatens diagonal win at index 8; AI must block at 8
        val blockRequired = listOf(
            Player.X, Player.O, null,
            null, Player.X, null,
            null, null, null
        )
        assertEquals(8, MinimaxAi.findBestMove(blockRequired, Player.O))
    }

    @Test
    fun `exhaustive proof that Minimax AI is unbeatable against every human line of play`() {
        var terminalGamesChecked = 0

        fun exploreHumanTurn(board: List<Player?>) {
            when (val outcome = TicTacToeEngine.evaluateOutcome(board)) {
                is GameOutcome.Win -> {
                    assertTrue(
                        "Minimax AI lost to human X on board $board!",
                        outcome.winner == Player.O
                    )
                    terminalGamesChecked++
                    return
                }
                GameOutcome.Draw -> {
                    terminalGamesChecked++
                    return
                }
                GameOutcome.InProgress -> Unit
            }

            // Try every possible valid move for Human (X)
            for (humanIndex in 0 until 9) {
                if (board[humanIndex] != null) continue
                val afterHuman = TicTacToeEngine.applyMove(board, humanIndex, Player.X)!!

                when (val humanOutcome = TicTacToeEngine.evaluateOutcome(afterHuman)) {
                    is GameOutcome.Win -> {
                        throw AssertionError("Human X won against Minimax AI on board $afterHuman")
                    }
                    GameOutcome.Draw -> {
                        terminalGamesChecked++
                    }
                    GameOutcome.InProgress -> {
                        val aiIndex = MinimaxAi.findBestMove(afterHuman, Player.O)
                        assertNotNull("AI must find a valid move", aiIndex)
                        assertNull("AI must never select occupied cell", afterHuman[aiIndex!!])
                        val afterAi = TicTacToeEngine.applyMove(afterHuman, aiIndex, Player.O)!!
                        exploreHumanTurn(afterAi)
                    }
                }
            }
        }

        exploreHumanTurn(TicTacToeEngine.createEmptyBoard())
        assertTrue("Expected hundreds of explored game trees, got $terminalGamesChecked", terminalGamesChecked > 100)
    }
}
