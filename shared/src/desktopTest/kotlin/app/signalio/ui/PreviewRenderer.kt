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
package app.signalio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.use
import app.signalio.core.model.ConnectionInfo
import app.signalio.core.model.ScanSnapshot
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.data.compare.ComparisonStore
import app.signalio.data.compare.ScanReference
import app.signalio.data.compare.averageReadings
import app.signalio.data.journal.ConnectionJournal
import app.signalio.data.latency.LatencyMonitor
import app.signalio.data.latency.Pinger
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.MemoryStore
import app.signalio.data.repository.ScanRepository
import app.signalio.data.scanner.WifiScanner
import app.signalio.data.vendor.VendorDb
import app.signalio.ui.i18n.FrStrings
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.screens.latency.LatencyScreen
import app.signalio.ui.screens.networks.CompareScreen
import app.signalio.ui.screens.networks.JournalScreen
import app.signalio.ui.theme.LocalIsWide
import app.signalio.ui.theme.SignalioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.jetbrains.skia.EncodedImageFormat
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import java.io.File
import kotlin.random.Random
import kotlin.test.Test

/**
 * Renders the new screens to PNG files without opening a window, to check them visually.
 * Only runs when SIGNALIO_PREVIEWS points to an output folder:
 *   SIGNALIO_PREVIEWS=/tmp/previews ./gradlew :shared:desktopTest --tests '*PreviewRenderer*'
 */
class PreviewRenderer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Fake scanner: three networks, the connection roams once and the signal dips below -75 dBm. */
    private val scanner =
        object : WifiScanner {
            override val isSupported = true

            override suspend fun requestPermissions() = true

            override fun scans(intervalMs: Long): Flow<ScanSnapshot> =
                flow {
                    var i = 0
                    while (true) {
                        val t = 1_764_600_000_000L + i * 4_000L
                        val roamed = i >= 4
                        val rssi = if (i in 6..8) -79 else -58 + Random.nextInt(-2, 3)
                        val nets =
                            listOf(
                                WifiNetwork(
                                    "Maison-5G",
                                    "aa:bb:cc:00:00:01",
                                    if (roamed) -70 else rssi,
                                    5240,
                                    48,
                                    WifiBand.GHZ_5,
                                ),
                                WifiNetwork(
                                    "Maison-5G",
                                    "aa:bb:cc:00:00:02",
                                    if (roamed) rssi else -74,
                                    5180,
                                    36,
                                    WifiBand.GHZ_5,
                                ),
                                WifiNetwork(
                                    "Maison",
                                    "aa:bb:cc:00:00:03",
                                    -63 + Random.nextInt(-2, 3),
                                    2437,
                                    6,
                                    WifiBand.GHZ_2_4,
                                ),
                                WifiNetwork("Voisin_2.4", "11:22:33:44:55:66", -77, 2462, 11, WifiBand.GHZ_2_4),
                            )
                        val bssid = if (roamed) "aa:bb:cc:00:00:02" else "aa:bb:cc:00:00:01"
                        emit(
                            ScanSnapshot(
                                nets,
                                t,
                                bssid,
                                ConnectionInfo(
                                    ssid = "Maison-5G",
                                    bssid = bssid,
                                    rssi = rssi,
                                    channel = if (roamed) 36 else 48,
                                    gateway = "192.168.1.1",
                                ),
                            ),
                        )
                        i++
                        delay(60)
                    }
                }
        }

    private val pinger =
        object : Pinger {
            override suspend fun ping(
                host: String,
                timeoutMs: Int,
            ): Float? {
                delay(5)
                return when {
                    Random.nextInt(40) == 0 -> null
                    host == "192.168.1.1" -> 2f + Random.nextFloat() * 3f
                    else -> 14f + Random.nextFloat() * 9f + if (Random.nextInt(15) == 0) 60f else 0f
                }
            }

            override suspend fun defaultGateway() = "192.168.1.1"
        }

    @Test
    fun renderPreviews() {
        val out = System.getenv("SIGNALIO_PREVIEWS")?.takeIf { it.isNotBlank() }?.let(::File) ?: return
        out.mkdirs()
        val settings = AppSettings(MemoryStore())
        val repo = ScanRepository(scanner, scope, VendorDb())
        val comparison = ComparisonStore(MemoryStore())
        val latency = LatencyMonitor(scope, repo, pinger)
        stopKoin()
        startKoin {
            modules(
                module {
                    single { settings }
                    single { repo }
                    single { comparison }
                    single { latency }
                    single { ConnectionJournal(repo, scope) { -75 } }
                },
            )
        }
        val journal =
            org.koin.core.context.GlobalContext
                .get()
                .get<ConnectionJournal>()
        check(journal.events.value.isEmpty())
        repo.start(0)
        Thread.sleep(400)
        // A "before" picture with weaker values, as if the router had been moved since.
        comparison.save(
            ScanReference(
                repo.latest.value.timestampMs - 3_600_000L,
                averageReadings(
                    repo.history.value.takeLast(5),
                ).map { it.copy(rssi = it.rssi - Random.nextInt(4, 12)) }.drop(1),
                repo.latest.value.connectedBssid,
            ),
        )
        latency.start()
        Thread.sleep(6_000) // ~6 probes per target

        render(out, "latency.png", 1100, 620) { LatencyScreen() }
        render(out, "compare.png", 1100, 620) { CompareScreen() }
        render(out, "journal.png", 1100, 520) { JournalScreen() }

        latency.stop()
        repo.stop()
        stopKoin()
    }

    private fun render(
        dir: File,
        name: String,
        w: Int,
        h: Int,
        content: @Composable () -> Unit,
    ) {
        ImageComposeScene(w, h, Density(1f)) {
            CompositionLocalProvider(LocalStrings provides FrStrings, LocalIsWide provides true) {
                SignalioTheme(darkTheme = true, dynamic = false, seed = Color(0xFF3086FF)) {
                    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                        Box(Modifier.fillMaxSize()) { content() }
                    }
                }
            }
        }.use { scene ->
            scene.render() // first frame starts the animations
            val img = scene.render(1_000_000_000L) // one second later: animations settled
            val png = img.encodeToData(EncodedImageFormat.PNG) ?: error("encode failed")
            File(dir, name).writeBytes(png.bytes)
        }
    }
}
