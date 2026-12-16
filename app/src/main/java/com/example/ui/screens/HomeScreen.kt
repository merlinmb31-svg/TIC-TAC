package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.GameMode
import com.example.domain.ScoreBoard
import com.example.ui.components.NeonHeroEmblem
import com.example.ui.components.NeonModeButton
import com.example.ui.components.ScorePanel
import com.example.ui.theme.NeonTheme

@Composable
fun HomeScreen(
    scores: ScoreBoard,
    onPlayMode: (GameMode) -> Unit,
    onOpenSettings: () -> Unit,
    onRequestResetScores: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        val isWideLandscape = maxWidth >= 640.dp && maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with Settings button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (isWideLandscape) 920.dp else 520.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, NeonTheme.extended.borderSubtle)
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            if (isWideLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 920.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HomeHeroHeader()
                        Spacer(modifier = Modifier.height(20.dp))
                        HomeScoreSection(
                            scores = scores,
                            onRequestResetScores = onRequestResetScores
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HomeModeButtons(onPlayMode = onPlayMode)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    HomeHeroHeader()

                    Spacer(modifier = Modifier.height(28.dp))

                    HomeModeButtons(onPlayMode = onPlayMode)

                    Spacer(modifier = Modifier.height(28.dp))

                    HomeScoreSection(
                        scores = scores,
                        onRequestResetScores = onRequestResetScores
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeHeroHeader() {
    val cyan = NeonTheme.extended.playerX
    val purple = NeonTheme.extended.playerO
    val white = MaterialTheme.colorScheme.onBackground

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(cyan.copy(alpha = 0.65f), purple.copy(alpha = 0.65f))
                )
            ),
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                NeonHeroEmblem(modifier = Modifier.fillMaxSize())
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val styledTitle = buildAnnotatedString {
            withStyle(SpanStyle(color = cyan)) {
                append(stringResource(R.string.home_title_neon))
            }
            append("\n")
            withStyle(SpanStyle(color = white)) {
                append(stringResource(R.string.home_title_tictactoe))
            }
        }

        Text(
            text = styledTitle,
            style = MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("home_title")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.2.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomeModeButtons(
    onPlayMode: (GameMode) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        NeonModeButton(
            title = stringResource(R.string.mode_play_friend),
            subtitle = stringResource(R.string.mode_play_friend_desc),
            icon = Icons.Rounded.Groups,
            gradientColors = listOf(
                NeonTheme.extended.playerXDeep,
                NeonTheme.extended.accentBlue
            ),
            glowAccent = NeonTheme.extended.playerX,
            onClick = { onPlayMode(GameMode.TWO_PLAYER) },
            modifier = Modifier.testTag("play_friend_button")
        )

        NeonModeButton(
            title = stringResource(R.string.mode_play_ai),
            subtitle = stringResource(R.string.mode_play_ai_desc),
            icon = Icons.Rounded.SmartToy,
            gradientColors = listOf(
                NeonTheme.extended.playerODeep,
                NeonTheme.extended.accentBlue
            ),
            glowAccent = NeonTheme.extended.playerO,
            onClick = { onPlayMode(GameMode.VS_AI) },
            modifier = Modifier.testTag("play_ai_button")
        )
    }
}

@Composable
private fun HomeScoreSection(
    scores: ScoreBoard,
    onRequestResetScores: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.score_panel_title),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TextButton(
                onClick = onRequestResetScores,
                modifier = Modifier.testTag("home_reset_scores_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_reset_scores),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        ScorePanel(
            scores = scores,
            playerXLabel = stringResource(R.string.score_label_player_x),
            playerOLabel = stringResource(R.string.score_label_player_o_ai),
            drawsLabel = stringResource(R.string.score_label_draws)
        )
    }
}
