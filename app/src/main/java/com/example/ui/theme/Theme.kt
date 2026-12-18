package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PriyaDarkColorScheme = darkColorScheme(
    primary = NeonViolet,
    onPrimary = TextPrimary,
    primaryContainer = CosmicSurfaceHigh,
    onPrimaryContainer = NeonVioletBright,
    secondary = NeonCyan,
    onSecondary = CosmicVoid,
    secondaryContainer = Color(0xFF0A2A36),
    onSecondaryContainer = NeonCyan,
    tertiary = NeonPink,
    onTertiary = CosmicVoid,
    background = CosmicVoid,
    onBackground = TextPrimary,
    surface = CosmicSurface,
    onSurface = TextPrimary,
    surfaceVariant = CosmicSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = CosmicBorder,
    error = GateCrimson,
    onError = TextPrimary
)

val PriyaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PriyaAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PriyaDarkColorScheme,
        typography = PriyaTypography,
        shapes = PriyaShapes,
        content = content
    )
}
