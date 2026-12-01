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
package app.signalio

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import app.signalio.core.update.UpdateState
import app.signalio.core.util.UnitPrefs
import app.signalio.data.map.TileCache
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.ThemeMode
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.i18n.resolveStrings
import app.signalio.ui.navigation.SignalioNav
import app.signalio.ui.screens.updates.updateNotification
import app.signalio.ui.theme.LocalUnits
import app.signalio.ui.theme.SignalioTheme
import org.koin.compose.koinInject

/**
 * @param windowChrome wraps the whole UI inside the app theme (the desktop title bar uses it so it
 * follows the accent color). Android keeps the default, which draws nothing around the content.
 */
@Composable
fun App(
    settings: AppSettings = koinInject(),
    repo: ScanRepository = koinInject(),
    updates: UpdateState = koinInject(),
    tiles: TileCache = koinInject(),
    windowChrome: @Composable (content: @Composable () -> Unit) -> Unit = { it() },
) {
    val mode by settings.themeMode.state.collectAsState()
    val interval by settings.scanIntervalSec.state.collectAsState()
    val pauseInBackground by settings.pauseInBackground.state.collectAsState()
    val foreground by repo.foreground.collectAsState()
    val dynamic by settings.dynamicColor.state.collectAsState()
    val black by settings.pureBlack.state.collectAsState()
    val accent by settings.accent.state.collectAsState()
    val style by settings.themeStyle.state.collectAsState()
    val font by settings.font.state.collectAsState()
    val lang by settings.language.state.collectAsState()
    val reduceMotion by settings.reduceMotion.state.collectAsState()
    val sUnit by settings.signalUnit.state.collectAsState()
    val dUnit by settings.distanceUnit.state.collectAsState()
    val vUnit by settings.speedUnit.state.collectAsState()
    val dark =
        when (mode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    val scanning = foreground || !pauseInBackground
    LaunchedEffect(interval, scanning) {
        repo.stop()
        if (scanning) repo.start(interval * 1000L)
    }
    DisposableEffect(Unit) { onDispose { repo.stop() } }
    // In the background (minimized window, app not visible) the map tiles are only memory: drop them.
    LaunchedEffect(foreground) { if (!foreground) tiles.trim() }
    val units = remember(sUnit, dUnit, vUnit) { UnitPrefs(sUnit, dUnit, vUnit) }
    val strings = resolveStrings(lang)
    // Update checks: at launch then every 12 h, a single small request each time.
    val currentStrings by rememberUpdatedState(strings)
    LaunchedEffect(Unit) { updates.runAutoChecks { r -> currentStrings.updateNotification(r) } }
    CompositionLocalProvider(LocalUnits provides units, LocalStrings provides strings) {
        SignalioTheme(dark, dynamic, black, Color(accent.argb), style, font, reduceMotion) {
            windowChrome {
                // Mirror the whole layout for right-to-left languages (the window chrome stays as is).
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (strings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) { SignalioNav() }
            }
        }
    }
}
