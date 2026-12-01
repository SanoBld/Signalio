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
package app.signalio.desktop

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.runtime.remember
import androidx.compose.ui.window.rememberWindowState
import app.signalio.App
import app.signalio.core.di.appModule
import app.signalio.data.location.LocationProvider
import app.signalio.data.map.HttpTileFetcher
import app.signalio.data.map.TileFetcher
import app.signalio.data.location.IpLocationProvider
import app.signalio.data.prefs.KeyValueStore
import app.signalio.data.prefs.PreferencesStore
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.chrome.DesktopWindowChrome
import app.signalio.data.scanner.WifiScanner
import app.signalio.data.scanner.createDesktopScanner
import app.signalio.data.speedtest.HttpSpeedTest
import app.signalio.data.speedtest.SpeedTest
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun main() {
    startKoin {
        modules(
            appModule,
            module {
                single<WifiScanner> { createDesktopScanner() }
                single<SpeedTest> { HttpSpeedTest() }
                single<KeyValueStore> { PreferencesStore() }
                single<LocationProvider> { IpLocationProvider() }
                single<TileFetcher> { HttpTileFetcher() }
            },
        )
    }
    application {
        val state = rememberWindowState(size = DpSize(1100.dp, 780.dp))
        val repo = remember { GlobalContext.get().get<ScanRepository>() }
        // No scanning (and no spawned processes) while the window is minimized.
        LaunchedEffect(state.isMinimized) {
            repo.setForeground(!state.isMinimized)
            if (state.isMinimized) {
                // Once minimized, collect and give the unused heap back to the OS (see jvmArgs in
                // build.gradle.kts): the process then sits at a fraction of its working size.
                delay(2_000)
                System.gc()
            }
        }
        Window(
            onCloseRequest = ::exitApplication,
            title = "Signalio",
            state = state,
            undecorated = true,
            transparent = true, // lets the chrome draw rounded corners
        ) {
            App(windowChrome = { content -> DesktopWindowChrome(state, ::exitApplication, content) })
        }
    }
}
