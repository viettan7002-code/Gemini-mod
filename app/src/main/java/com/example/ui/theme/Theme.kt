package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CementOrangeColorScheme = darkColorScheme(
    primary = LiquidOrange,
    onPrimary = CementSurfaceDeep,
    primaryContainer = LiquidOrangeSubtle,
    onPrimaryContainer = LiquidOrangeSoft,
    secondary = LiquidOrangeSoft,
    onSecondary = CementSurfaceDeep,
    secondaryContainer = CementSurfaceElevated,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = CosmicCyan,
    onTertiary = CosmicDeep,
    background = CementBackground,
    onBackground = TextPrimaryLight,
    surface = CementSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = CementSurfaceElevated,
    onSurfaceVariant = TextSecondaryMuted,
    surfaceContainerLowest = CementSurfaceDeep,
    surfaceContainerLow = CementBackground,
    surfaceContainer = CementSurface,
    surfaceContainerHigh = CementSurfaceElevated,
    outline = LiquidOrangeGlow,
    outlineVariant = OutlineCement,
    error = ErrorCoral,
    onError = CementSurfaceDeep
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KinhGeminiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CementOrangeColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
