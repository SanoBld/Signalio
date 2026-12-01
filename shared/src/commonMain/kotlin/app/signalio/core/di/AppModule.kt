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
package app.signalio.core.di

import app.signalio.data.heatmap.HeatmapEngine
import app.signalio.data.heatmap.HeatmapState
import app.signalio.data.prefs.AppSettings
import app.signalio.data.repository.ScanRepository
import app.signalio.data.speedtest.SpeedTestState
import app.signalio.data.vendor.VendorDb
import app.signalio.domain.analysis.ChannelAnalyzer
import app.signalio.domain.analysis.InsightEngine
import app.signalio.ui.screens.networks.NetworksState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

val appModule =
    module {
        single { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
        single { AppSettings(get()) }
        single { VendorDb() }
        single {
            val settings: AppSettings = get()
            ScanRepository(get(), get(), get()) { settings.historySize.value }
        }
        single { ChannelAnalyzer() }
        single { InsightEngine() }
        single { NetworksState(get(), get(), get()) }
        single { HeatmapEngine() }
        single {
            app.signalio.data.map
                .TileCache(get(), get())
        }
        single { HeatmapState(get(), get(), get()) }
        single { SpeedTestState(get(), get(), get(), get()) }
        single {
            app.signalio.core.update
                .UpdateState(get(), get())
        }
        single {
            app.signalio.data.latency
                .LatencyMonitor(get(), get())
        }
        single {
            app.signalio.data.compare
                .ComparisonStore(get())
        }
        // Created at start so the log records events from launch, not only once its screen is opened.
        single(createdAtStart = true) {
            val settings: AppSettings = get()
            app.signalio.data.journal
                .ConnectionJournal(get(), get()) { settings.alertThreshold.value }
        }
    }
