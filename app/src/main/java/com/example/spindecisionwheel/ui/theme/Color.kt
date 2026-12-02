package com.example.spindecisionwheel.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

internal object Palette {
    val background = Color(0xFF090B20)
    val backgroundSecondary = Color(0xFF17143B)
    val backgroundTertiary = Color(0xFF10152F)
    val surface = Color(0xFF1D203D)
    val elevated = Color(0xFF292747)
    val accent = Color(0xFF8B5CF6)
    val cyan = Color(0xFF22D3EE)
    val primary = Color(0xFFB8B3FF)
    val ink = Color(0xFFF7F8FF)
    val secondary = Color(0xFFA9ABC5)
    val border = Color(0xFF39365C)
    val onPrimary = Color(0xFF0B0D21)
    val error = Color(0xFFFFA8C6)
    val scrim = Color(0xB3060716)

    val panel = Brush.linearGradient(listOf(elevated, backgroundSecondary, backgroundTertiary))
    val homeHero = Brush.linearGradient(listOf(Color(0xFF35224F), Color(0xFF201C3D), Color(0xFF14344A)))
    val glassBorder = Brush.linearGradient(listOf(accent.copy(alpha = .65f), border, cyan.copy(alpha = .38f)))
    val primaryAction = Brush.horizontalGradient(listOf(Color(0xFFA477F2), Color(0xFF7761DC)))
}
