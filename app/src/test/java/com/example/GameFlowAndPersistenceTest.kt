package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.data.DataStoreGameRepository
import com.example.domain.GameMode
import com.example.domain.GameOutcome
import com.example.domain.Player
import com.example.domain.ScoreBoard
import com.example.viewmodel.AppDestination
import com.example.viewmodel.GameViewModel
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class GameFlowAndPersistenceTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `two player mode plays full game updates scores and restarts cleanly`() = runBlocking {
        val dsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val prefsFile = File(tempFolder.root, "two_player_test.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(scope = dsScope) { prefsFile }
            val repository = DataStoreGameRepository(dataStore)
            val viewModel = GameViewModel(repository, aiMoveDelayMs = 0L, resultOverlayDelayMs = 0L)

            viewModel.startNewGame(GameMode.TWO_PLAYER)
            assertEquals(AppDestination.GAME, viewModel.uiState.value.currentDestination)
            assertEquals(Player.X, viewModel.uiState.value.currentTurn)

            // X:0, O:3, X:1, O:4, X:2 -> X wins top row
            viewModel.onCellClicked(0)
            assertEquals(Player.O, viewModel.uiState.value.currentTurn)

            // Occupied cell click must be ignored
            viewModel.onCellClicked(0)
            assertEquals(Player.X, viewModel.uiState.value.board[0])
            assertEquals(Player.O, viewModel.uiState.value.currentTurn)

            viewModel.onCellClicked(3)
            viewModel.onCellClicked(1)
            viewModel.onCellClicked(4)
            viewModel.onCellClicked(2)

            val updatedScores = withTimeout(3000L) {
                viewModel.uiState.first { it.scores.playerXWins == 1 && it.showResultOverlay }
            }

            val outcome = updatedScores.outcome
            assertTrue(outcome is GameOutcome.Win)
            assertEquals(Player.X, (outcome as GameOutcome.Win).winner)
            assertEquals(listOf(0, 1, 2), outcome.winningLine)

            // Moves after game ends must be ignored
            viewModel.onCellClicked(8)
            assertEquals(null, viewModel.uiState.value.board[8])

            // Score updated in DataStore
            assertEquals(ScoreBoard(playerXWins = 1, playerOOrAiWins = 0, draws = 0), repository.scoresFlow.first())

            // Restart clears board while keeping saved scores
            viewModel.restartGame()
            assertTrue(viewModel.uiState.value.board.all { it == null })
            assertEquals(GameOutcome.InProgress, viewModel.uiState.value.outcome)
            assertFalse(viewModel.uiState.value.showResultOverlay)
            assertEquals(1, viewModel.uiState.value.scores.playerXWins)
        } finally {
            dsScope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun `ai mode responds automatically and plays validly to completion`() = runBlocking {
        val dsScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val prefsFile = File(tempFolder.root, "ai_mode_test.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(scope = dsScope) { prefsFile }
            val repository = DataStoreGameRepository(dataStore)
            val viewModel = GameViewModel(repository, aiMoveDelayMs = 0L, resultOverlayDelayMs = 0L)

            viewModel.startNewGame(GameMode.VS_AI)

            // User plays X at corner 0; AI should automatically play O
            viewModel.onCellClicked(0)

            val boardAfterFirstMove = viewModel.uiState.value.board
            assertEquals(Player.X, boardAfterFirstMove[0])
            assertEquals(1, boardAfterFirstMove.count { it == Player.O })
            assertEquals(Player.X, viewModel.uiState.value.currentTurn)
            assertFalse(viewModel.uiState.value.isAiThinking)

            // Play deliberately weak moves so AI wins or draws
            val weakOrder = listOf(1, 7, 5, 6, 8, 2, 3)
            for (cell in weakOrder) {
                if (viewModel.uiState.value.outcome !is GameOutcome.InProgress) break
                if (viewModel.uiState.value.board[cell] == null) {
                    viewModel.onCellClicked(cell)
                }
            }

            val finalState = withTimeout(3000L) {
                viewModel.uiState.first { it.scores.totalGames == 1 }
            }
            val finalOutcome = finalState.outcome
            assertTrue(
                "AI must win or draw against human, never lose",
                finalOutcome is GameOutcome.Draw ||
                    (finalOutcome is GameOutcome.Win && finalOutcome.winner == Player.O)
            )
            assertEquals(1, repository.scoresFlow.first().totalGames)
        } finally {
            dsScope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun `scores and settings persist across restart and reset clears scores`() = runBlocking {
        val prefsFile = File(tempFolder.root, "persistence_test.preferences_pb")

        // First app session: record scores and toggle settings
        val scope1 = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val ds1 = PreferenceDataStoreFactory.create(scope = scope1) { prefsFile }
            val repo1 = DataStoreGameRepository(ds1)
            repo1.recordOutcome(GameOutcome.Win(Player.X, listOf(0, 1, 2)))
            repo1.recordOutcome(GameOutcome.Win(Player.O, listOf(0, 4, 8)))
            repo1.recordOutcome(GameOutcome.Draw)
            repo1.setSoundEnabled(false)
            repo1.setVibrationEnabled(false)
            assertEquals(ScoreBoard(1, 1, 1), repo1.scoresFlow.first())
        } finally {
            scope1.coroutineContext[Job]?.cancelAndJoin()
        }

        // Second simulated app launch reading the exact same persisted DataStore file
        val scope2 = CoroutineScope(Dispatchers.IO + SupervisorJob())
        try {
            val ds2 = PreferenceDataStoreFactory.create(scope = scope2) { prefsFile }
            val repo2 = DataStoreGameRepository(ds2)
            val viewModel2 = GameViewModel(repo2, aiMoveDelayMs = 0L, resultOverlayDelayMs = 0L)

            val loadedState = withTimeout(3000L) {
                viewModel2.uiState.first {
                    it.scores == ScoreBoard(1, 1, 1) &&
                        !it.settings.soundEnabled &&
                        !it.settings.vibrationEnabled
                }
            }
            assertEquals(ScoreBoard(1, 1, 1), loadedState.scores)
            assertFalse(loadedState.settings.soundEnabled)
            assertFalse(loadedState.settings.vibrationEnabled)

            // Confirm reset dialog clears all scores and persists the reset
            viewModel2.requestResetScores()
            assertTrue(viewModel2.uiState.value.showResetDialog)
            viewModel2.confirmResetScores()

            val resetState = withTimeout(3000L) {
                viewModel2.uiState.first { it.scores == ScoreBoard(0, 0, 0) }
            }
            assertFalse(resetState.showResetDialog)
            assertEquals(ScoreBoard(0, 0, 0), repo2.scoresFlow.first())
        } finally {
            scope2.coroutineContext[Job]?.cancelAndJoin()
        }
    }
}
