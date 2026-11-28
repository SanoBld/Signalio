/*
 * Signalio
 * Copyright (C) 2026 Signalio Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Portions derived from WiFiAnalyzer (VREM Software Development, GPL-3.0+)
 * and Metrolist (GPL-3.0). See THIRD_PARTY_LICENSES.md.
 */
package app.signalio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.material3.dynamicColorScheme

private val DefaultSeed = Color(0xFF4FD1C5)

private val SignalioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

private fun signalioTypography(): Typography {
    val b = Typography()
    return b.copy(
        displaySmall = b.displaySmall.copy(fontWeight = FontWeight.Bold),
        headlineMedium = b.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = b.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = b.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = b.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = b.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

private fun ColorScheme.pureBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0B0B0B),
    surfaceContainer = Color(0xFF121212),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF232323),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SignalioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamic: Boolean = true,
    pureBlack: Boolean = false,
    seed: Color = DefaultSeed,
    content: @Composable () -> Unit,
) {
    val platform = if (dynamic) platformColorScheme(darkTheme) else null
    val base = platform ?: remember(darkTheme, seed) {
        dynamicColorScheme(seedColor = seed, isDark = darkTheme, style = PaletteStyle.Expressive)
    }
    val scheme = if (darkTheme && pureBlack) base.pureBlack() else base
    MaterialExpressiveTheme(
        colorScheme = scheme,
        motionScheme = MotionScheme.expressive(),
        shapes = SignalioShapes,
        typography = remember { signalioTypography() },
        content = content,
    )
}
