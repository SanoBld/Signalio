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
package app.signalio.ui.chrome

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.WindowState
import java.awt.Dimension
import javax.imageio.ImageIO

private val MinWindow = Dimension(760, 560)

/**
 * Desktop window wrapper. The window keeps the system title bar and borders, so the operating system
 * keeps managing it: Windows snap layouts, Aero Snap, tiling on Linux, the macOS green button and so on.
 * This only adds a minimum size and the F11 / Esc fullscreen shortcut. Must be called inside the app theme.
 */
@Composable
fun WindowScope.DesktopWindowChrome(
    state: WindowState,
    content: @Composable () -> Unit,
) {
    window.minimumSize = MinWindow
    // Icon shown in the system title bar and the taskbar.
    LaunchedEffect(Unit) {
        runCatching {
            Thread
                .currentThread()
                .contextClassLoader
                ?.getResourceAsStream("icons/signalio.png")
                ?.use { ImageIO.read(it) }
                ?.let { window.setIconImages(listOf(it)) }
        }
    }
    Box(
        Modifier.fillMaxSize().onPreviewKeyEvent { e ->
            if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val fullscreen = state.placement == WindowPlacement.Fullscreen
            when {
                e.key == Key.F11 -> {
                    state.placement = if (fullscreen) WindowPlacement.Floating else WindowPlacement.Fullscreen
                    true
                }
                e.key == Key.Escape && fullscreen -> {
                    state.placement = WindowPlacement.Floating
                    true
                }
                else -> false
            }
        },
    ) { content() }
}
