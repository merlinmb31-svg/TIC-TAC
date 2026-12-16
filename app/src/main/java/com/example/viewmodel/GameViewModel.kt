package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.domain.GameMode
import com.example.domain.GameOutcome
import com.example.domain.MinimaxAi
import com.example.domain.Player
import com.example.domain.ScoreBoard
import com.example.domain.TicTacToeEngine
import com.example.domain.UserSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination {
    HOME,
    GAME,
    SETTINGS
}

enum class FeedbackEvent {
    MOVE_X,
    MOVE_O,
    WIN,
    LOSS,
    DRAW,
    BUTTON_TAP
}

data class GameUiState(
    val currentDestination: AppDestination = AppDestination.HOME,
    val gameMode: GameMode = GameMode.TWO_PLAYER,
    val board: List<Player?> = TicTacToeEngine.createEmptyBoard(),
    val currentTurn: Player = Player.X,
    val outcome: GameOutcome = GameOutcome.InProgress,
    val isAiThinking: Boolean = false,
    val showResultOverlay: Boolean = false,
    val showResetDialog: Boolean = false,
    val scores: ScoreBoard = ScoreBoard(),
    val settings: UserSettings = UserSettings(),
    val lastPlacedIndex: Int? = null
)

class GameViewModel(
    private val repository: GameRepository,
    private val aiMoveDelayMs: Long = DEFAULT_AI_DELAY_MS,
    private val resultOverlayDelayMs: Long = DEFAULT_RESULT_DELAY_MS
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _feedbackEvents = MutableSharedFlow<FeedbackEvent>(extraBufferCapacity = 8)
    val feedbackEvents: SharedFlow<FeedbackEvent> = _feedbackEvents.asSharedFlow()

    private var aiTurnJob: Job? = null
    private var overlayJob: Job? = null

    init {
        viewModelScope.launch {
            repository.scoresFlow.collect { scores ->
                _uiState.update { it.copy(scores = scores) }
            }
        }
        viewModelScope.launch {
            repository.settingsFlow.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
    }

    fun startNewGame(mode: GameMode) {
        cancelPendingJobs()
        emitFeedback(FeedbackEvent.BUTTON_TAP)
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.GAME,
                gameMode = mode,
                board = TicTacToeEngine.createEmptyBoard(),
                currentTurn = Player.X,
                outcome = GameOutcome.InProgress,
                isAiThinking = false,
                showResultOverlay = false,
                lastPlacedIndex = null
            )
        }
    }

    fun restartGame() {
        cancelPendingJobs()
        emitFeedback(FeedbackEvent.BUTTON_TAP)
        _uiState.update {
            it.copy(
                board = TicTacToeEngine.createEmptyBoard(),
                currentTurn = Player.X,
                outcome = GameOutcome.InProgress,
                isAiThinking = false,
                showResultOverlay = false,
                lastPlacedIndex = null
            )
        }
    }

    fun navigateHome() {
        cancelPendingJobs()
        emitFeedback(FeedbackEvent.BUTTON_TAP)
        _uiState.update {
            it.copy(
                currentDestination = AppDestination.HOME,
                isAiThinking = false,
                showResultOverlay = false
            )
        }
    }

    fun openSettings() {
        emitFeedback(FeedbackEvent.BUTTON_TAP)
        _uiState.update {
            it.copy(currentDestination = AppDestination.SETTINGS)
        }
    }

    fun requestResetScores() {
        emitFeedback(FeedbackEvent.BUTTON_TAP)
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetScoresDialog() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun confirmResetScores() {
        emitFeedback(FeedbackEvent.BUTTON_TAP)
        _uiState.update { it.copy(showResetDialog = false) }
        viewModelScope.launch {
            repository.resetScores()
        }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
        }
        if (enabled) {
            _feedbackEvents.tryEmit(FeedbackEvent.BUTTON_TAP)
        }
    }

    fun toggleVibration(enabled: Boolean) {
        viewModelScope.launch {
            repository.setVibrationEnabled(enabled)
        }
        emitFeedback(FeedbackEvent.BUTTON_TAP)
    }

    fun onCellClicked(index: Int) {
        val state = _uiState.value
        if (state.currentDestination != AppDestination.GAME) return
        if (state.isAiThinking) return
        if (state.outcome !is GameOutcome.InProgress) return
        if (state.gameMode == GameMode.VS_AI && state.currentTurn != Player.X) return

        val updatedBoard = TicTacToeEngine.applyMove(state.board, index, state.currentTurn) ?: return
        val newOutcome = TicTacToeEngine.evaluateOutcome(updatedBoard)
        val placedPlayer = state.currentTurn

        emitFeedback(if (placedPlayer == Player.X) FeedbackEvent.MOVE_X else FeedbackEvent.MOVE_O)

        when (newOutcome) {
            is GameOutcome.InProgress -> {
                val nextTurn = placedPlayer.opponent()
                val shouldTriggerAi = state.gameMode == GameMode.VS_AI && nextTurn == Player.O
                _uiState.update {
                    it.copy(
                        board = updatedBoard,
                        currentTurn = nextTurn,
                        outcome = newOutcome,
                        isAiThinking = shouldTriggerAi,
                        lastPlacedIndex = index
                    )
                }
                if (shouldTriggerAi) {
                    scheduleAiMove(updatedBoard)
                }
            }

            is GameOutcome.Win, GameOutcome.Draw -> {
                handleTerminalOutcome(
                    updatedBoard = updatedBoard,
                    outcome = newOutcome,
                    gameMode = state.gameMode,
                    lastIndex = index
                )
            }
        }
    }

    private fun scheduleAiMove(boardSnapshot: List<Player?>) {
        aiTurnJob?.cancel()
        aiTurnJob = viewModelScope.launch {
            if (aiMoveDelayMs > 0L) {
                delay(aiMoveDelayMs)
            }
            val currentState = _uiState.value
            if (currentState.currentDestination != AppDestination.GAME ||
                currentState.gameMode != GameMode.VS_AI ||
                currentState.outcome !is GameOutcome.InProgress ||
                currentState.board != boardSnapshot
            ) {
                return@launch
            }

            val aiMoveIndex = MinimaxAi.findBestMove(currentState.board, Player.O) ?: return@launch
            val updatedBoard = TicTacToeEngine.applyMove(currentState.board, aiMoveIndex, Player.O)
                ?: return@launch
            val newOutcome = TicTacToeEngine.evaluateOutcome(updatedBoard)

            emitFeedback(FeedbackEvent.MOVE_O)

            when (newOutcome) {
                is GameOutcome.InProgress -> {
                    _uiState.update {
                        it.copy(
                            board = updatedBoard,
                            currentTurn = Player.X,
                            outcome = newOutcome,
                            isAiThinking = false,
                            lastPlacedIndex = aiMoveIndex
                        )
                    }
                }

                is GameOutcome.Win, GameOutcome.Draw -> {
                    handleTerminalOutcome(
                        updatedBoard = updatedBoard,
                        outcome = newOutcome,
                        gameMode = GameMode.VS_AI,
                        lastIndex = aiMoveIndex
                    )
                }
            }
        }
    }

    private fun handleTerminalOutcome(
        updatedBoard: List<Player?>,
        outcome: GameOutcome,
        gameMode: GameMode,
        lastIndex: Int
    ) {
        _uiState.update {
            it.copy(
                board = updatedBoard,
                outcome = outcome,
                isAiThinking = false,
                lastPlacedIndex = lastIndex
            )
        }

        viewModelScope.launch {
            repository.recordOutcome(outcome)
        }

        overlayJob?.cancel()
        overlayJob = viewModelScope.launch {
            if (resultOverlayDelayMs > 0L) {
                delay(resultOverlayDelayMs)
            }
            val feedback = when (outcome) {
                is GameOutcome.Win -> {
                    if (gameMode == GameMode.VS_AI && outcome.winner == Player.O) {
                        FeedbackEvent.LOSS
                    } else {
                        FeedbackEvent.WIN
                    }
                }
                GameOutcome.Draw -> FeedbackEvent.DRAW
                GameOutcome.InProgress -> null
            }
            feedback?.let { emitFeedback(it) }
            _uiState.update { current ->
                if (current.outcome == outcome && current.currentDestination == AppDestination.GAME) {
                    current.copy(showResultOverlay = true)
                } else {
                    current
                }
            }
        }
    }

    private fun emitFeedback(event: FeedbackEvent) {
        _feedbackEvents.tryEmit(event)
    }

    private fun cancelPendingJobs() {
        aiTurnJob?.cancel()
        aiTurnJob = null
        overlayJob?.cancel()
        overlayJob = null
    }

    companion object {
        const val DEFAULT_AI_DELAY_MS = 460L
        const val DEFAULT_RESULT_DELAY_MS = 480L

        fun factory(repository: GameRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                        return GameViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
    }
}
