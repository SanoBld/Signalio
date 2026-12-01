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
package app.signalio.core.export

import app.signalio.core.model.ConnectionInfo
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.UnitPrefs
import app.signalio.core.util.formatFullDateTime
import app.signalio.core.util.isoUtc
import app.signalio.core.util.speed
import app.signalio.data.speedtest.SpeedResult
import app.signalio.domain.analysis.ChannelAnalyzer
import app.signalio.domain.analysis.Insight
import app.signalio.ui.i18n.Strings

private fun pad(
    s: String,
    n: Int,
) = if (s.length >= n) s.take(n) else s.padEnd(n)

/** Text lines of the full professional report (rendered to PDF). */
fun reportLines(
    all: List<WifiNetwork>,
    conn: ConnectionInfo?,
    analyzer: ChannelAnalyzer,
    insights: List<Insight>,
    speed: SpeedResult?,
    t: Strings,
    u: UnitPrefs,
    now: Long,
): List<String> =
    buildList {
        add("SIGNALIO - ${t.reportTitle}")
        add(formatFullDateTime(now))
        add("=".repeat(60))
        add("")
        add("${all.size} ${t.netCountLabel}")
        listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6).forEach { b ->
            val n = all.count { it.band == b }
            if (n > 0) {
                val best = analyzer.rate(all, b).maxByOrNull { it.score }
                add("  ${b.label}: $n" + (best?.let { "  (${t.recommended}: ${t.channelN(it.channel)})" } ?: ""))
            }
        }
        if (conn != null && conn.ssid.isNotBlank()) {
            add("")
            add("-- ${t.connectedPill} --")
            add("${t.networkName}: ${conn.ssid}  BSSID ${conn.bssid}")
            conn.rssi?.let { add("${t.strength}: $it dBm") }
            conn.channel?.let { add("${t.channel}: $it") }
            conn.linkSpeedMbps?.let { add("${t.linkSpeed}: $it Mbps") }
            if (conn.ip.isNotBlank()) add("IP ${conn.ip}  ${t.gateway} ${conn.gateway}  DNS ${conn.dns}")
        }
        if (speed != null) {
            add("")
            add("-- ${t.secSpeedDetails} (${formatFullDateTime(speed.ts)}) --")
            add("${t.download}: ${u.speed(speed.down)}   ${t.upload}: ${u.speed(speed.up)}")
            add("${t.ping}: ${speed.pingMs} ms   ${t.jitter}: ${speed.jitterMs} ms   ${t.server}: ${speed.server}")
        }
        if (insights.isNotEmpty()) {
            add("")
            add("-- ${t.insightsTitle} --")
            insights.forEach { add("* ${t.insightTitle(it)}: ${t.insightDetail(it)}") }
        }
        add("")
        add("-- ${t.viewTable} --")
        add(
            pad("SSID", 22) + pad("BSSID", 18) + pad("Band", 8) + pad("Ch", 4) + pad("W", 5) + pad("dBm", 5) +
                "Security",
        )
        all.sortedByDescending { it.rssi }.forEach { n ->
            add(
                pad(
                    n.ssid.ifBlank { t.hiddenNetwork },
                    21,
                ) + " " + pad(n.bssid, 17) + " " + pad(n.band.label, 7) + " " +
                    pad("${n.channel}", 3) +
                    " " +
                    pad("${n.width.mhz}", 4) +
                    " " +
                    pad("${n.rssi}", 4) +
                    " " +
                    n.security,
            )
        }
    }

fun sessionCsv(list: List<app.signalio.core.model.ScanSnapshot>): String =
    buildString {
        appendLine("Time,SSID,BSSID,Band,Channel,Signal (dBm),Connected")
        list.forEach { snap ->
            val ts = formatFullDateTime(snap.timestampMs)
            snap.networks.forEach { n ->
                val ssid =
                    if (n.ssid.any { it == ',' || it == '"' }) {
                        "\"" +
                            n.ssid.replace(
                                "\"",
                                "\"\"",
                            ) + "\""
                    } else {
                        n.ssid
                    }
                appendLine(
                    "$ts,$ssid,${n.bssid},${n.band.label},${n.channel},${n.rssi},${n.bssid.equals(
                        snap.connectedBssid,
                        true,
                    )}",
                )
            }
        }
    }

/** One row per measurement, one column per access point heard (dBm), plus the strongest AP at that spot. */
fun heatmapCsv(
    points: List<app.signalio.core.model.HeatmapPoint>,
    names: Map<String, String>,
): String =
    buildString {
        val aps = points.flatMap { it.readings.keys }.distinct().sortedBy { names[it].orEmpty() + it }

        fun q(v: String) = "\"" + v.replace("\"", "\"\"") + "\""
        appendLine(
            (
                listOf("Point", "X (m)", "Y (m)", "Time (UTC)", "Epoch (ms)", "Best AP", "Best (dBm)") +
                    aps.map { q((names[it].orEmpty().ifBlank { "<hidden>" }) + " [" + it + "]") }
            ).joinToString(","),
        )
        points.forEachIndexed { i, p ->
            val best = p.readings.maxByOrNull { it.value }
            appendLine(
                (
                    listOf(i + 1, p.x, p.y, isoUtc(p.ts), p.ts, best?.key.orEmpty(), best?.value ?: p.rssi) +
                        aps.map { p.readings[it] ?: "" }
                ).joinToString(",") { it.toString() },
            )
        }
    }
