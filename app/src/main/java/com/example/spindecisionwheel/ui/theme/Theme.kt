package com.example.spindecisionwheel.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val colors = darkColorScheme(
    primary = Palette.primary,
    onPrimary = Palette.onPrimary,
    background = Palette.background,
    onBackground = Palette.ink,
    surface = Palette.surface,
    onSurface = Palette.ink,
    onSurfaceVariant = Palette.secondary,
    outline = Palette.border,
    error = Palette.error,
)

@Composable
fun SpinDecisionWheelTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = Typography, content = content)
}
