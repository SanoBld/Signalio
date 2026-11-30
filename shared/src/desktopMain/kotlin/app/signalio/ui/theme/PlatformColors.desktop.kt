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

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import com.materialkolor.PaletteStyle
import com.materialkolor.material3.dynamicColorScheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Builds the color scheme from the operating system accent color (Windows, macOS, GNOME, KDE).
 * The accent is read once at start and again each time the window regains focus (typically after the
 * user changed it in the system settings), so nothing polls in the background.
 */
@Composable
actual fun platformColorScheme(dark: Boolean): ColorScheme? {
    var accent by remember { mutableStateOf<Color?>(null) }
    val focused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focused) {
        if (!focused && accent != null) return@LaunchedEffect
        val c = withContext(Dispatchers.IO) { SystemAccent.read() }
        if (c != null && c != accent) accent = c
    }
    val seed = accent ?: return null
    return remember(seed, dark) { dynamicColorScheme(seedColor = seed, isDark = dark, style = PaletteStyle.TonalSpot) }
}
