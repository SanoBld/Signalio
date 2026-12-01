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
package app.signalio.data

import app.signalio.core.model.ConnectionInfo
import app.signalio.core.model.ScanSnapshot
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.data.compare.CompareStatus
import app.signalio.data.compare.ComparisonStore
import app.signalio.data.compare.ScanReference
import app.signalio.data.compare.averageReadings
import app.signalio.data.compare.compareScans
import app.signalio.data.journal.JournalDetector
import app.signalio.data.journal.JournalKind
import app.signalio.data.latency.LatencyGrade
import app.signalio.data.latency.latencyGrade
import app.signalio.data.latency.latencyStats
import app.signalio.data.latency.parsePingOutput
import app.signalio.data.prefs.MemoryStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DiagnosticsToolsTest {
    @Test
    fun parsesPingOutputOfEverySystem() {
        assertEquals(12f, parsePingOutput("Reply from 1.1.1.1: bytes=32 time=12ms TTL=57"))
        assertEquals(12f, parsePingOutput("Réponse de 1.1.1.1 : octets=32 temps=12 ms TTL=57"))
        assertEquals(0.5f, parsePingOutput("Antwort von 192.168.1.1: Bytes=32 Zeit<1ms TTL=64"))
        assertEquals(3f, parsePingOutput("来自 1.1.1.1 的回复: 字节=32 时间=3ms TTL=57"))
        assertEquals(14.2f, parsePingOutput("64 bytes from 1.1.1.1: icmp_seq=0 ttl=57 time=14.2 ms"))
        assertNull(parsePingOutput("Request timed out."))
        assertNull(parsePingOutput("Reply from 192.168.1.20: Destination host unreachable."))
    }

    @Test
    fun latencyStatsAndGrade() {
        val s = latencyStats(listOf(10f, 12f, null, 14f))
        assertEquals(12f, s.avg)
        assertEquals(10f, s.min)
        assertEquals(14f, s.max)
        assertEquals(25, s.lossPercent)
        assertEquals(2f, s.jitter) // |12-10| and |14-12|
        assertEquals(LatencyGrade.POOR, latencyGrade(s)) // 25 % loss
        assertEquals(LatencyGrade.EXCELLENT, latencyGrade(latencyStats(listOf(4f, 5f, 4f))))
        assertNull(latencyGrade(latencyStats(listOf(null, null))))
    }

    private fun net(
        bssid: String,
        rssi: Int,
        ssid: String = "Home",
    ) = WifiNetwork(ssid, bssid, rssi, 2437, 6, WifiBand.GHZ_2_4)

    @Test
    fun comparesBeforeAndAfter() {
        val before =
            ScanReference(
                1L,
                averageReadings(
                    listOf(
                        ScanSnapshot(listOf(net("aa", -70), net("bb", -60)), 1L),
                        ScanSnapshot(listOf(net("aa", -72), net("bb", -60)), 2L),
                    ),
                ),
                connectedBssid = "aa",
            )
        val after = averageReadings(listOf(ScanSnapshot(listOf(net("AA", -55), net("cc", -80)), 3L)))
        val s = compareScans(before, after, connectedBssid = null)
        assertEquals(1, s.common)
        assertEquals(1, s.added)
        assertEquals(1, s.removed)
        assertEquals(16f, s.meanDelta) // -71 (average) -> -55
        assertEquals(16, s.connected?.delta)
        assertEquals(CompareStatus.BOTH, s.rows.first().status) // largest change first
    }

    @Test
    fun referenceSurvivesARestart() {
        val store = MemoryStore()
        ComparisonStore(
            store,
        ).save(ScanReference(42L, averageReadings(listOf(ScanSnapshot(listOf(net("aa", -60)), 1L)))))
        assertEquals(42L, ComparisonStore(store).reference.value?.takenAtMs)
    }

    private fun snap(
        at: Long,
        ssid: String?,
        bssid: String = "",
        rssi: Int = -50,
        channel: Int = 6,
    ) = ScanSnapshot(
        emptyList(),
        at,
        connection =
            ssid?.let {
                ConnectionInfo(ssid = it, bssid = bssid, rssi = rssi, channel = channel)
            },
    )

    @Test
    fun journalDetectsConnectionEvents() {
        val d = JournalDetector { -75 }
        val kinds =
            listOf(
                snap(1, "Home", "aa"),
                snap(2, "Home", "aa"),
                snap(3, "Home", "bb"), // roamed
                snap(4, "Home", "bb", channel = 11), // channel changed
                snap(5, "Home", "bb", rssi = -80, channel = 11), // low
                snap(6, "Home", "bb", rssi = -74, channel = 11), // still low (hysteresis)
                snap(7, "Home", "bb", rssi = -70, channel = 11), // back to normal
                snap(8, null), // disconnected
            ).flatMap { d.next(it) }.map { it.kind }
        assertEquals(
            listOf(
                JournalKind.CONNECTED,
                JournalKind.ROAMED,
                JournalKind.CHANNEL_CHANGED,
                JournalKind.SIGNAL_LOW,
                JournalKind.SIGNAL_OK,
                JournalKind.DISCONNECTED,
            ),
            kinds,
        )
    }
}
