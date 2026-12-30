package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DualPadColorScheme = darkColorScheme(
    primary = PsElectricBlue,
    onPrimary = ObsidianDeep,
    primaryContainer = PsDeepBlue,
    onPrimaryContainer = TextPrimary,
    secondary = StatusConnectedGreen,
    onSecondary = ObsidianDeep,
    secondaryContainer = ObsidianSurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = SymbolSquarePink,
    background = ObsidianDeep,
    onBackground = TextPrimary,
    surface = ObsidianBase,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = ObsidianBase,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline.copy(alpha = 0.5f),
    error = StatusErrorRed,
    onError = ObsidianDeep
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun DualPad5Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DualPadColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
