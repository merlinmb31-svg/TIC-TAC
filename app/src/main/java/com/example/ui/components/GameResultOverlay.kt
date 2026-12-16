package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.GameMode
import com.example.domain.GameOutcome
import com.example.domain.Player
import com.example.ui.theme.NeonTheme

@Composable
fun GameResultOverlay(
    visible: Boolean,
    outcome: GameOutcome,
    gameMode: GameMode,
    onPlayAgain: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && outcome !is GameOutcome.InProgress,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.76f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            val isAiWin = outcome is GameOutcome.Win &&
                gameMode == GameMode.VS_AI &&
                outcome.winner == Player.O

            val accentColor = when (outcome) {
                is GameOutcome.Win -> {
                    if (outcome.winner == Player.X) NeonTheme.extended.playerX else NeonTheme.extended.playerO
                }
                GameOutcome.Draw, GameOutcome.InProgress -> NeonTheme.extended.accentBlue
            }

            val title = when (outcome) {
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
                GameOutcome.InProgress -> ""
            }

            val subtitle = when {
                outcome is GameOutcome.Draw -> stringResource(R.string.result_subtitle_draw)
                isAiWin -> stringResource(R.string.result_subtitle_ai_win)
                else -> stringResource(R.string.result_subtitle_win)
            }

            val badgeIcon = when {
                outcome is GameOutcome.Draw -> Icons.Rounded.Balance
                isAiWin -> Icons.Rounded.SmartToy
                else -> Icons.Rounded.EmojiEvents
            }

            val gradientColors = when (outcome) {
                is GameOutcome.Win -> if (outcome.winner == Player.X) {
                    listOf(NeonTheme.extended.playerXDeep, NeonTheme.extended.accentBlue)
                } else {
                    listOf(NeonTheme.extended.playerODeep, NeonTheme.extended.accentBlue)
                }
                else -> listOf(NeonTheme.extended.accentBlueDeep, NeonTheme.extended.accentBlue)
            }

            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.86f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(240)),
                exit = scaleOut(targetScale = 0.92f) + fadeOut(tween(150))
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 380.dp)
                        .testTag("result_overlay"),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.5.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.9f),
                                NeonTheme.extended.borderSubtle
                            )
                        )
                    ),
                    shadowElevation = 20.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = title,
                            style = MaterialTheme.typography.displayMedium,
                            color = accentColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("result_title")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(26.dp))

                        NeonPrimaryActionButton(
                            text = stringResource(R.string.action_play_again),
                            icon = Icons.Rounded.Replay,
                            gradientColors = gradientColors,
                            onClick = onPlayAgain,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("play_again_button")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        NeonSecondaryActionButton(
                            text = stringResource(R.string.action_return_home),
                            icon = Icons.Rounded.Home,
                            accentColor = NeonTheme.extended.borderSubtle,
                            onClick = onReturnHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("return_home_button")
                        )
                    }
                }
            }
        }
    }
}
