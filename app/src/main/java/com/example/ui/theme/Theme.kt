package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NeonExtendedColors(
    val playerX: Color = ElectricCyan,
    val playerXDeep: Color = ElectricCyanDeep,
    val playerO: Color = NeonPurple,
    val playerODeep: Color = NeonPurpleDeep,
    val accentBlue: Color = NeonBlue,
    val accentBlueDeep: Color = NeonBlueDeep,
    val cellSurface: Color = CharcoalCell,
    val elevatedCard: Color = CharcoalElevated,
    val borderSubtle: Color = SubtleBorder,
    val danger: Color = DangerRose
)

val LocalNeonColors = staticCompositionLocalOf { NeonExtendedColors() }

private val NeonDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DeepNavyBg,
    primaryContainer = CharcoalElevated,
    onPrimaryContainer = MainWhite,
    secondary = NeonPurple,
    onSecondary = MainWhite,
    secondaryContainer = CharcoalElevated,
    onSecondaryContainer = MainWhite,
    tertiary = NeonBlue,
    onTertiary = MainWhite,
    background = DeepNavyBg,
    onBackground = MainWhite,
    surface = CharcoalCard,
    onSurface = MainWhite,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = MutedGrey,
    outline = SubtleBorder,
    outlineVariant = CharcoalElevated,
    error = DangerRose,
    onError = DeepNavyBg
)

private val NeonShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NeonTicTacToeTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalNeonColors provides NeonExtendedColors()
    ) {
        MaterialTheme(
            colorScheme = NeonDarkColorScheme,
            typography = NeonTypography,
            shapes = NeonShapes,
            content = content
        )
    }
}

object NeonTheme {
    val extended: NeonExtendedColors
        @Composable
        get() = LocalNeonColors.current
}
