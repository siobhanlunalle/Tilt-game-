package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val CyberNeonColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepNavyBg,
    primaryContainer = NavyCard,
    onPrimaryContainer = NeonCyan,
    secondary = NeonMagenta,
    onSecondary = TextPrimary,
    secondaryContainer = NavySurface,
    onSecondaryContainer = NeonMagentaBright,
    tertiary = NeonGold,
    onTertiary = DeepNavyBg,
    background = DeepNavyBg,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextSecondary,
    outline = NavyBorder,
    error = NeonMagentaBright,
    onError = TextPrimary,
)

private val TiltQuestShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TiltQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CyberNeonColorScheme,
        typography = TiltQuestTypography,
        shapes = TiltQuestShapes,
        content = content,
    )
}
