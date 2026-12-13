package com.nexusai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NexusDarkColorScheme = darkColorScheme(
    primary = NexusPalette.Primary,
    onPrimary = NexusPalette.Background,
    secondary = NexusPalette.Cyan,
    onSecondary = NexusPalette.Background,
    tertiary = NexusPalette.Mint,
    background = NexusPalette.Background,
    onBackground = NexusPalette.TextPrimary,
    surface = NexusPalette.Surface,
    onSurface = NexusPalette.TextPrimary,
    surfaceVariant = NexusPalette.SurfaceRaised,
    onSurfaceVariant = NexusPalette.TextSecondary,
    outline = NexusPalette.Outline,
    error = Color(0xFFFF737A)
)

@Composable
fun NexusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexusDarkColorScheme,
        typography = NexusTypography,
        content = content
    )
}
