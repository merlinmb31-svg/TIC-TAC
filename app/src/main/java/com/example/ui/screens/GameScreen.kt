package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.GameMode
import com.example.domain.GameOutcome
import com.example.domain.Player
import com.example.ui.components.GameResultOverlay
import com.example.ui.components.NeonBoard
import com.example.ui.components.NeonPrimaryActionButton
import com.example.ui.components.NeonSecondaryActionButton
import com.example.ui.components.ScorePanel
import com.example.ui.theme.NeonTheme
import com.example.viewmodel.GameUiState

@Composable
fun GameScreen(
    uiState: GameUiState,
    onCellClick: (Int) -> Unit,
    onRestartGame: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onNavigateHome)

    val playerXLabel = if (uiState.gameMode == GameMode.VS_AI) {
        stringResource(R.string.score_label_you)
    } else {
        stringResource(R.string.score_label_player_x)
    }
    val playerOLabel = if (uiState.gameMode == GameMode.VS_AI) {
        stringResource(R.string.score_label_ai)
    } else {
        stringResource(R.string.score_label_player_o)
    }

    val activeTurnForScore = if (uiState.outcome is GameOutcome.InProgress) {
        uiState.currentTurn
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            val isWideLandscape = maxWidth >= 600.dp && maxWidth > maxHeight

            if (isWideLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 960.dp)
                        .align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        NeonBoard(
                            board = uiState.board,
                            outcome = uiState.outcome,
                            currentTurn = uiState.currentTurn,
                            isInputEnabled = !uiState.isAiThinking && uiState.outcome is GameOutcome.InProgress,
                            onCellClick = onCellClick,
                            modifier = Modifier
                                .fillMaxHeight(0.92f)
                                .widthIn(max = 420.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GameTopBar(
                            gameMode = uiState.gameMode,
                            onNavigateHome = onNavigateHome,
                            onRestartGame = onRestartGame
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TurnStatusPill(
                                gameMode = uiState.gameMode,
                                currentTurn = uiState.currentTurn,
                                outcome = uiState.outcome,
                                isAiThinking = uiState.isAiThinking
                            )

                            ScorePanel(
                                scores = uiState.scores,
                                playerXLabel = playerXLabel,
                                playerOLabel = playerOLabel,
                                drawsLabel = stringResource(R.string.score_label_draws),
                                activeTurn = activeTurnForScore
                            )
                        }

                        GameBottomActions(
                            onRestartGame = onRestartGame,
                            onNavigateHome = onNavigateHome
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 500.dp)
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    GameTopBar(
                        gameMode = uiState.gameMode,
                        onNavigateHome = onNavigateHome,
                        onRestartGame = onRestartGame
                    )

                    ScorePanel(
                        scores = uiState.scores,
                        playerXLabel = playerXLabel,
                        playerOLabel = playerOLabel,
                        drawsLabel = stringResource(R.string.score_label_draws),
                        activeTurn = activeTurnForScore
                    )

                    TurnStatusPill(
                        gameMode = uiState.gameMode,
                        currentTurn = uiState.currentTurn,
                        outcome = uiState.outcome,
                        isAiThinking = uiState.isAiThinking
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        NeonBoard(
                            board = uiState.board,
                            outcome = uiState.outcome,
                            currentTurn = uiState.currentTurn,
                            isInputEnabled = !uiState.isAiThinking && uiState.outcome is GameOutcome.InProgress,
                            onCellClick = onCellClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 380.dp)
                        )
                    }

                    GameBottomActions(
                        onRestartGame = onRestartGame,
                        onNavigateHome = onNavigateHome
                    )
                }
            }
        }

        GameResultOverlay(
            visible = uiState.showResultOverlay,
            outcome = uiState.outcome,
            gameMode = uiState.gameMode,
            onPlayAgain = onRestartGame,
            onReturnHome = onNavigateHome
        )
    }
}

@Composable
private fun GameTopBar(
    gameMode: GameMode,
    onNavigateHome: () -> Unit,
    onRestartGame: () -> Unit
) {
    val badgeColor = if (gameMode == GameMode.VS_AI) {
        NeonTheme.extended.playerO
    } else {
        NeonTheme.extended.playerX
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, NeonTheme.extended.borderSubtle)
        ) {
            IconButton(
                onClick = onNavigateHome,
                modifier = Modifier.testTag("back_home_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back_home),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = badgeColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
        ) {
            Text(
                text = if (gameMode == GameMode.VS_AI) {
                    stringResource(R.string.mode_badge_ai)
                } else {
                    stringResource(R.string.mode_badge_friend)
                },
                style = MaterialTheme.typography.labelSmall,
                color = badgeColor,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, NeonTheme.extended.borderSubtle)
        ) {
            IconButton(
                onClick = onRestartGame,
                modifier = Modifier.testTag("top_restart_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = stringResource(R.string.cd_restart_game),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun TurnStatusPill(
    gameMode: GameMode,
    currentTurn: Player,
    outcome: GameOutcome,
    isAiThinking: Boolean
) {
    val pulseTransition = rememberInfiniteTransition(label = "turn_dot_pulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    val statusText = when (outcome) {
        is GameOutcome.Win -> when {
            gameMode == GameMode.VS_AI && outcome.winner == Player.X ->
                stringResource(R.string.result_you_win)
            gameMode == GameMode.VS_AI && outcome.winner == Player.O ->
                stringResource(R.string.result_ai_wins)
            outcome.winner == Player.X ->
                stringResource(R.string.result_player_x_wins)
            else ->
                stringResource(R.string.result_player_o_wins)
        }
        GameOutcome.Draw -> stringResource(R.string.result_draw)
        GameOutcome.InProgress -> when {
            gameMode == GameMode.VS_AI && isAiThinking ->
                stringResource(R.string.turn_ai_thinking)
            gameMode == GameMode.VS_AI ->
                stringResource(R.string.turn_your_turn)
            currentTurn == Player.X ->
                stringResource(R.string.turn_player_x)
            else ->
                stringResource(R.string.turn_player_o)
        }
    }

    val accentColor by animateColorAsState(
        targetValue = when (outcome) {
            is GameOutcome.Win -> {
                if (outcome.winner == Player.X) NeonTheme.extended.playerX else NeonTheme.extended.playerO
            }
            GameOutcome.Draw -> NeonTheme.extended.accentBlue
            GameOutcome.InProgress -> {
                if (currentTurn == Player.X) NeonTheme.extended.playerX else NeonTheme.extended.playerO
            }
        },
        animationSpec = tween(260),
        label = "turn_pill_accent"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.50f)),
        modifier = Modifier.testTag("turn_indicator")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .alpha(if (outcome is GameOutcome.InProgress) dotAlpha else 1f)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor
            )
        }
    }
}

@Composable
private fun GameBottomActions(
    onRestartGame: () -> Unit,
    onNavigateHome: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NeonSecondaryActionButton(
            text = stringResource(R.string.action_back_home),
            icon = Icons.Rounded.Home,
            accentColor = NeonTheme.extended.borderSubtle,
            onClick = onNavigateHome,
            modifier = Modifier
                .weight(1f)
                .testTag("bottom_home_button")
        )

        NeonPrimaryActionButton(
            text = stringResource(R.string.action_restart_game),
            icon = Icons.Rounded.Replay,
            gradientColors = listOf(
                NeonTheme.extended.accentBlueDeep,
                NeonTheme.extended.accentBlue
            ),
            onClick = onRestartGame,
            modifier = Modifier
                .weight(1.35f)
                .testTag("restart_game_button")
        )
    }
}
