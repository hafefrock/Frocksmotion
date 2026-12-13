package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val FrocksmotionDarkScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = StudioObsidian,
    primaryContainer = StudioSurfaceHighlight,
    onPrimaryContainer = ElectricCyan,
    secondary = StudioIndigo,
    onSecondary = TextPrimary,
    secondaryContainer = StudioSurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = MotionCoral,
    onTertiary = TextPrimary,
    background = StudioObsidian,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = StudioBorder,
    outlineVariant = StudioBorderSubtle
)

val FrocksmotionShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FrocksmotionTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FrocksmotionDarkScheme,
        typography = FrocksmotionTypography,
        shapes = FrocksmotionShapes,
        content = content
    )
}
