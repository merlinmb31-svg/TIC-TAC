package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.GameOutcome
import com.example.domain.Player
import com.example.ui.theme.NeonTheme

@Composable
fun NeonBoard(
    board: List<Player?>,
    outcome: GameOutcome,
    currentTurn: Player,
    isInputEnabled: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val winningLine = (outcome as? GameOutcome.Win)?.winningLine.orEmpty()
    val winner = (outcome as? GameOutcome.Win)?.winner

    val frameAccentColor by animateColorAsState(
        targetValue = when {
            winner == Player.X -> NeonTheme.extended.playerX.copy(alpha = 0.7f)
            winner == Player.O -> NeonTheme.extended.playerO.copy(alpha = 0.7f)
            outcome is GameOutcome.Draw -> NeonTheme.extended.accentBlue.copy(alpha = 0.55f)
            currentTurn == Player.X -> NeonTheme.extended.playerX.copy(alpha = 0.32f)
            else -> NeonTheme.extended.playerO.copy(alpha = 0.32f)
        },
        animationSpec = tween(300),
        label = "board_frame_accent"
    )

    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .testTag("game_board"),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    frameAccentColor,
                    NeonTheme.extended.borderSubtle,
                    frameAccentColor.copy(alpha = 0.65f)
                )
            )
        ),
        shadowElevation = 12.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (col in 0 until 3) {
                            val index = row * 3 + col
                            val cellValue = board[index]
                            val isWinningCell = index in winningLine
                            val isDimmed = winningLine.isNotEmpty() && !isWinningCell

                            NeonBoardCell(
                                index = index,
                                row = row + 1,
                                col = col + 1,
                                player = cellValue,
                                isWinningCell = isWinningCell,
                                isDimmed = isDimmed,
                                clickable = isInputEnabled && cellValue == null && outcome is GameOutcome.InProgress,
                                onClick = { onCellClick(index) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }

            // Animated glowing strike-through line on win
            if (outcome is GameOutcome.Win) {
                WinningStrikeOverlay(
                    winningLine = outcome.winningLine,
                    winner = outcome.winner,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun NeonBoardCell(
    index: Int,
    row: Int,
    col: Int,
    player: Player?,
    isWinningCell: Boolean,
    isDimmed: Boolean,
    clickable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerColor = when (player) {
        Player.X -> NeonTheme.extended.playerX
        Player.O -> NeonTheme.extended.playerO
        null -> NeonTheme.extended.borderSubtle
    }

    val cellBackground by animateColorAsState(
        targetValue = when {
            isWinningCell -> playerColor.copy(alpha = 0.20f)
            player != null -> NeonTheme.extended.cellSurface
            else -> NeonTheme.extended.cellSurface.copy(alpha = 0.85f)
        },
        animationSpec = tween(250),
        label = "cell_bg_$index"
    )

    val cellBorderColor by animateColorAsState(
        targetValue = when {
            isWinningCell -> playerColor.copy(alpha = 0.95f)
            player != null -> playerColor.copy(alpha = if (isDimmed) 0.16f else 0.36f)
            else -> NeonTheme.extended.borderSubtle.copy(alpha = 0.7f)
        },
        animationSpec = tween(250),
        label = "cell_border_$index"
    )

    val description = if (player == null) {
        stringResource(R.string.cd_cell_empty, row, col)
    } else {
        stringResource(R.string.cd_cell_occupied, row, col, player.symbol)
    }

    val cellShape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .clip(cellShape)
            .background(cellBackground)
            .border(
                width = if (isWinningCell) 2.dp else 1.dp,
                color = cellBorderColor,
                shape = cellShape
            )
            .semantics { contentDescription = description }
            .testTag("cell_$index")
            .clickable(
                enabled = clickable,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (player != null) {
            AnimatedNeonSymbol(
                player = player,
                isWinningCell = isWinningCell,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            )
        }
    }
}

@Composable
private fun WinningStrikeOverlay(
    winningLine: List<Int>,
    winner: Player,
    modifier: Modifier = Modifier
) {
    val lineProgress = remember(winningLine) { Animatable(0f) }
    LaunchedEffect(winningLine) {
        lineProgress.snapTo(0f)
        lineProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
        )
    }

    val color = when (winner) {
        Player.X -> NeonTheme.extended.playerX
        Player.O -> NeonTheme.extended.playerO
    }
    val coreWhite = MaterialTheme.colorScheme.onBackground

    Canvas(modifier = modifier) {
        if (winningLine.size < 3) return@Canvas
        val firstIndex = winningLine.first()
        val lastIndex = winningLine.last()

        val startCenter = cellCenterOffset(firstIndex, size.width, size.height)
        val endCenter = cellCenterOffset(lastIndex, size.width, size.height)

        val currentEnd = Offset(
            x = startCenter.x + (endCenter.x - startCenter.x) * lineProgress.value,
            y = startCenter.y + (endCenter.y - startCenter.y) * lineProgress.value
        )

        val strokeWidth = size.minDimension * 0.028f
        drawLine(
            color = color.copy(alpha = 0.28f),
            start = startCenter,
            end = currentEnd,
            strokeWidth = strokeWidth * 3.4f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color.copy(alpha = 0.85f),
            start = startCenter,
            end = currentEnd,
            strokeWidth = strokeWidth * 1.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = coreWhite.copy(alpha = 0.92f),
            start = startCenter,
            end = currentEnd,
            strokeWidth = strokeWidth * 0.5f,
            cap = StrokeCap.Round
        )
    }
}

private fun cellCenterOffset(index: Int, width: Float, height: Float): Offset {
    val row = index / 3
    val col = index % 3
    val cellW = width / 3f
    val cellH = height / 3f
    return Offset(
        x = col * cellW + cellW / 2f,
        y = row * cellH + cellH / 2f
    )
}
