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

import android.app.Application
import app.signalio.core.di.appModule
import app.signalio.data.location.AndroidLocationProvider
import app.signalio.data.map.HttpTileFetcher
import app.signalio.data.map.TileFetcher
import app.signalio.data.location.LocationProvider
import app.signalio.data.prefs.KeyValueStore
import app.signalio.data.prefs.SharedPrefsStore
import app.signalio.data.scanner.AndroidWifiScanner
import app.signalio.data.speedtest.HttpSpeedTest
import app.signalio.data.speedtest.SpeedTest
import app.signalio.data.scanner.WifiScanner
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class SignalioApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SignalioApplication)
            modules(
                appModule,
                module {
                    single<WifiScanner> { AndroidWifiScanner(androidContext()) }
                    single<SpeedTest> { HttpSpeedTest() }
                    single<KeyValueStore> { SharedPrefsStore(androidContext()) }
                    single<LocationProvider> { AndroidLocationProvider(androidContext()) }
                    single<TileFetcher> { HttpTileFetcher() }
                },
            )
        }
    }
}
