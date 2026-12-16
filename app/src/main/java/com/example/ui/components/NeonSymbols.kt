package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.domain.Player
import com.example.ui.theme.NeonTheme

@Composable
fun AnimatedNeonSymbol(
    player: Player,
    isWinningCell: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember(player) { Animatable(0f) }
    LaunchedEffect(player) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        )
    }

    val pulseTransition = rememberInfiniteTransition(label = "win_symbol_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "win_glow_alpha"
    )

    val neonColor = when (player) {
        Player.X -> NeonTheme.extended.playerX
        Player.O -> NeonTheme.extended.playerO
    }
    val coreWhite = MaterialTheme.colorScheme.onBackground
    val glowStrength = if (isWinningCell) pulseAlpha else 0.72f

    Canvas(modifier = modifier.fillMaxSize()) {
        when (player) {
            Player.X -> drawNeonX(
                progress = progress.value,
                color = neonColor,
                coreColor = coreWhite,
                glowStrength = glowStrength
            )
            Player.O -> drawNeonO(
                progress = progress.value,
                color = neonColor,
                coreColor = coreWhite,
                glowStrength = glowStrength
            )
        }
    }
}

@Composable
fun NeonHeroEmblem(
    modifier: Modifier = Modifier
) {
    val cyan = NeonTheme.extended.playerX
    val purple = NeonTheme.extended.playerO
    val blue = NeonTheme.extended.accentBlue
    val coreWhite = MaterialTheme.colorScheme.onBackground

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeThin = size.minDimension * 0.045f

        // Subtle glowing hash lines
        val gridAlpha = 0.55f
        val thirdW = w / 3f
        val thirdH = h / 3f
        val inset = size.minDimension * 0.06f

        listOf(
            Offset(thirdW, inset) to Offset(thirdW, h - inset),
            Offset(thirdW * 2f, inset) to Offset(thirdW * 2f, h - inset),
            Offset(inset, thirdH) to Offset(w - inset, thirdH),
            Offset(inset, thirdH * 2f) to Offset(w - inset, thirdH * 2f)
        ).forEach { (start, end) ->
            drawLine(
                color = blue.copy(alpha = 0.24f),
                start = start,
                end = end,
                strokeWidth = strokeThin * 2.4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = blue.copy(alpha = gridAlpha),
                start = start,
                end = end,
                strokeWidth = strokeThin,
                cap = StrokeCap.Round
            )
        }

        // Mini cyan X in center cell
        val cellPad = thirdW * 0.26f
        val xLeft = thirdW + cellPad
        val xTop = thirdH + cellPad
        val xRight = thirdW * 2f - cellPad
        val xBottom = thirdH * 2f - cellPad
        val xStroke = size.minDimension * 0.06f
        drawGlowSegment(Offset(xLeft, xTop), Offset(xRight, xBottom), cyan, coreWhite, xStroke, 0.9f)
        drawGlowSegment(Offset(xRight, xTop), Offset(xLeft, xBottom), cyan, coreWhite, xStroke, 0.9f)

        // Mini purple O in top-right cell
        val oCenter = Offset(thirdW * 2.5f, thirdH * 0.5f)
        val oRadius = thirdW * 0.26f
        drawCircle(
            color = purple.copy(alpha = 0.22f),
            radius = oRadius,
            center = oCenter,
            style = Stroke(width = xStroke * 2.8f)
        )
        drawCircle(
            color = purple,
            radius = oRadius,
            center = oCenter,
            style = Stroke(width = xStroke)
        )
        drawCircle(
            color = coreWhite.copy(alpha = 0.75f),
            radius = oRadius,
            center = oCenter,
            style = Stroke(width = xStroke * 0.32f)
        )

        // Secondary subtle cyan X in bottom-left cell
        val blLeft = cellPad
        val blTop = thirdH * 2f + cellPad
        val blRight = thirdW - cellPad
        val blBottom = h - cellPad
        drawGlowSegment(Offset(blLeft, blTop), Offset(blRight, blBottom), cyan, coreWhite, xStroke * 0.85f, 0.55f)
        drawGlowSegment(Offset(blRight, blTop), Offset(blLeft, blBottom), cyan, coreWhite, xStroke * 0.85f, 0.55f)
    }
}

private fun DrawScope.drawNeonX(
    progress: Float,
    color: Color,
    coreColor: Color,
    glowStrength: Float
) {
    val padding = size.minDimension * 0.24f
    val strokeWidth = size.minDimension * 0.105f
    val left = padding
    val top = padding
    val right = size.width - padding
    val bottom = size.height - padding

    val firstLegProgress = (progress * 2f).coerceIn(0f, 1f)
    if (firstLegProgress > 0f) {
        val start = Offset(left, top)
        val end = Offset(
            left + (right - left) * firstLegProgress,
            top + (bottom - top) * firstLegProgress
        )
        drawGlowSegment(start, end, color, coreColor, strokeWidth, glowStrength)
    }

    val secondLegProgress = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)
    if (secondLegProgress > 0f) {
        val start = Offset(right, top)
        val end = Offset(
            right - (right - left) * secondLegProgress,
            top + (bottom - top) * secondLegProgress
        )
        drawGlowSegment(start, end, color, coreColor, strokeWidth, glowStrength)
    }
}

private fun DrawScope.drawNeonO(
    progress: Float,
    color: Color,
    coreColor: Color,
    glowStrength: Float
) {
    val padding = size.minDimension * 0.23f
    val strokeWidth = size.minDimension * 0.105f
    val diameter = size.minDimension - padding * 2f
    val topLeft = Offset(
        (size.width - diameter) / 2f,
        (size.height - diameter) / 2f
    )
    val arcSize = Size(diameter, diameter)
    val sweepAngle = 360f * progress

    if (sweepAngle <= 0f) return

    // Outer wide soft bloom
    drawArc(
        color = color.copy(alpha = 0.18f * glowStrength),
        startAngle = -90f,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth * 2.9f, cap = StrokeCap.Round)
    )
    // Mid neon halo
    drawArc(
        color = color.copy(alpha = 0.40f * glowStrength),
        startAngle = -90f,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth * 1.75f, cap = StrokeCap.Round)
    )
    // Crisp primary neon tube
    drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
    // Bright inner filament core
    drawArc(
        color = coreColor.copy(alpha = 0.80f),
        startAngle = -90f,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth * 0.30f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawGlowSegment(
    start: Offset,
    end: Offset,
    color: Color,
    coreColor: Color,
    strokeWidth: Float,
    glowStrength: Float
) {
    drawLine(
        color = color.copy(alpha = 0.18f * glowStrength),
        start = start,
        end = end,
        strokeWidth = strokeWidth * 2.9f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color.copy(alpha = 0.40f * glowStrength),
        start = start,
        end = end,
        strokeWidth = strokeWidth * 1.75f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    drawLine(
        color = coreColor.copy(alpha = 0.80f),
        start = start,
        end = end,
        strokeWidth = strokeWidth * 0.30f,
        cap = StrokeCap.Round
    )
}
