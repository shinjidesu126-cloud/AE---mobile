package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AuraFxDarkColorScheme = darkColorScheme(
    primary = AePrimaryVioletBright,
    onPrimary = Color.Black,
    primaryContainer = AePrimaryViolet.copy(alpha = 0.25f),
    onPrimaryContainer = AePrimaryVioletBright,
    secondary = AeCyanGlow,
    onSecondary = Color.Black,
    secondaryContainer = AeCyanAccent.copy(alpha = 0.25f),
    onSecondaryContainer = AeCyanGlow,
    tertiary = AeKeyframeGold,
    onTertiary = Color.Black,
    tertiaryContainer = AeKeyframeGold.copy(alpha = 0.2f),
    onTertiaryContainer = AeKeyframeGold,
    background = StudioBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = StudioSurfaceBorder,
    outlineVariant = StudioSurfaceActive,
    error = AePlayheadRed,
    onError = Color.White
)

@Composable
fun AuraFxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AuraFxDarkColorScheme,
        typography = Typography,
        content = content
    )
}
