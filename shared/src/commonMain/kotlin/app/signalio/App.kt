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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.ThemeMode
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.navigation.SignalioNav
import app.signalio.ui.theme.SignalioTheme
import org.koin.compose.koinInject

@Composable
fun App(settings: AppSettings = koinInject(), repo: ScanRepository = koinInject()) {
    val mode by settings.themeMode.collectAsState()
    val interval by settings.scanIntervalSec.collectAsState()
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    LaunchedEffect(interval) {
        repo.stop()
        repo.start(interval * 1000L)
    }
    DisposableEffect(Unit) { onDispose { repo.stop() } }
    SignalioTheme(dark) { SignalioNav() }
}
