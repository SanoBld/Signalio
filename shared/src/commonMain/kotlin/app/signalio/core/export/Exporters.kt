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

import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Rssi
import app.signalio.core.util.UnitPrefs
import app.signalio.core.util.distance
import app.signalio.core.util.estimateDistanceMeters
import app.signalio.core.util.fixed
import app.signalio.core.util.formatFullDateTime
import app.signalio.core.util.isoUtc
import app.signalio.core.util.parseCapabilities
import app.signalio.core.util.speed
import app.signalio.data.speedtest.SpeedResult
import app.signalio.ui.i18n.Strings
import kotlin.math.abs

private fun cell(v: Any?): String {
    val s = v?.toString().orEmpty()
    return if (s.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
        "\"" +
            s.replace(
                "\"",
                "\"\"",
            ) + "\""
    } else {
        s
    }
}

private fun row(vararg c: Any?): String = c.joinToString(",") { cell(it) }

fun networksCsv(list: List<WifiNetwork>): String =
    buildString {
        appendLine(
            row(
                "SSID",
                "Hidden",
                "BSSID",
                "Band",
                "Channel",
                "Frequency (MHz)",
                "Center freq (MHz)",
                "Width (MHz)",
                "Signal (dBm)",
                "Signal (%)",
                "Est. distance (m)",
                "Security",
                "Standard",
                "Vendor",
                "Capabilities",
                "Seen at (local)",
                "Seen at (UTC)",
                "Epoch (ms)",
            ),
        )
        list.forEach { n ->
            val center = if (n.centerFreq0 > 0) n.centerFreq0 else n.frequencyMhz
            appendLine(
                row(
                    n.ssid,
                    n.ssid.isBlank(),
                    n.bssid,
                    n.band.label,
                    n.channel,
                    n.frequencyMhz,
                    center,
                    n.width.mhz,
                    n.rssi,
                    Rssi.percent(n.rssi),
                    fixed(estimateDistanceMeters(n.rssi, n.frequencyMhz).toFloat()),
                    n.security,
                    n.standard,
                    n.vendor,
                    n.capabilities,
                    formatFullDateTime(n.timestampMs),
                    isoUtc(n.timestampMs),
                    n.timestampMs,
                ),
            )
        }
    }

fun networksText(
    list: List<WifiNetwork>,
    t: Strings,
    now: Long,
): String =
    buildString {
        appendLine("Signalio - ${list.size} ${t.netCountLabel}")
        appendLine(formatFullDateTime(now))
        appendLine()
        list.forEachIndexed { i, n ->
            appendLine("${i + 1}. ${n.ssid.ifBlank { t.hiddenNetwork }}")
            appendLine("   ${n.bssid}")
            appendLine(
                "   ${n.band.label} - ${t.channelShort} ${n.channel} - ${n.width.mhz} MHz - ${n.rssi} dBm (${Rssi.percent(
                    n.rssi,
                )}%)",
            )
            val extra = listOf(n.security, n.standard, n.vendor).filter { it.isNotBlank() }.joinToString(" - ")
            if (extra.isNotBlank()) appendLine("   $extra")
        }
    }

/** Everything the network detail screen shows, as text. */
fun networkDetailText(
    n: WifiNetwork,
    all: List<WifiNetwork>,
    u: UnitPrefs,
    t: Strings,
): String =
    buildString {
        val half = n.width.mhz / 2
        val center = if (n.centerFreq0 > 0) n.centerFreq0 else n.frequencyMhz
        val sameChannel = all.count { it.bssid != n.bssid && it.band == n.band && it.channel == n.channel }
        val reach = if (n.band == WifiBand.GHZ_2_4) 4 else 0
        val overlapping = all.count { it.bssid != n.bssid && it.band == n.band && abs(it.channel - n.channel) <= reach }
        val sec = parseCapabilities(n.capabilities)

        fun line(
            label: String,
            value: String,
        ) {
            if (value.isNotBlank()) appendLine("$label: $value")
        }
        appendLine(n.ssid.ifBlank { t.hiddenNetwork })
        appendLine("-".repeat(24))
        line("BSSID", n.bssid)
        line(t.vendor, n.vendor)
        line(t.security, n.security)
        line(t.wifiStandard, n.standard)
        appendLine()
        line(t.strength, "${n.rssi} dBm / ${Rssi.percent(n.rssi)}%")
        line(t.estDistance, u.distance(estimateDistanceMeters(n.rssi, n.frequencyMhz)))
        line(t.lastSeen, formatFullDateTime(n.timestampMs))
        appendLine()
        line(t.band, n.band.label)
        line(t.channel, "${n.channel}")
        line(t.frequency, "${n.frequencyMhz} MHz")
        line(t.centerFreq, "$center MHz")
        line(t.freqRange, "${center - half} - ${center + half} MHz")
        line(t.width, "${n.width.mhz} MHz")
        line(t.onThisChannel, "$sameChannel")
        line(t.overlapping, "$overlapping")
        if (n.capabilities.isNotBlank()) {
            appendLine()
            line(t.protocol, sec.protocols.joinToString(", ").ifBlank { n.security })
            line(t.authentication, sec.auth.joinToString(", "))
            line(t.encryption, sec.ciphers.joinToString(", "))
            line(t.wps, if (sec.wps) t.yes else t.no)
            line("Capabilities", n.capabilities)
        }
        val same = if (n.ssid.isBlank()) emptyList() else all.filter { it.ssid == n.ssid && it.bssid != n.bssid }
        if (same.isNotEmpty()) {
            appendLine()
            appendLine(t.secAccessPoints)
            same.sortedByDescending { it.rssi }.forEach { ap ->
                appendLine("- ${ap.bssid} - ${ap.band.label} - ${t.channelShort} ${ap.channel} - ${ap.rssi} dBm")
            }
        }
    }

fun speedResultText(
    r: SpeedResult,
    u: UnitPrefs,
    t: Strings,
): String =
    buildString {
        fun line(
            label: String,
            value: String,
        ) {
            if (value.isNotBlank()) appendLine("$label: $value")
        }
        appendLine("Signalio - ${t.secSpeedDetails}")
        appendLine("-".repeat(24))
        line(t.dateLabel, formatFullDateTime(r.ts))
        line(t.server, r.server)
        line(t.serverHost, r.serverHost)
        line(t.serverLocation, r.serverColo)
        line(t.publicIp, r.publicIp)
        appendLine()
        line(t.download, u.speed(r.down))
        if (r.downPeak > 0f) line("${t.download} - ${t.peakSpeed}", u.speed(r.downPeak))
        if (r.downBytes > 0L) line("${t.download} - ${t.dataUsed}", t.dataSize(r.downBytes))
        line(t.upload, u.speed(r.up))
        if (r.upPeak > 0f) line("${t.upload} - ${t.peakSpeed}", u.speed(r.upPeak))
        if (r.upBytes > 0L) line("${t.upload} - ${t.dataUsed}", t.dataSize(r.upBytes))
        appendLine()
        line(t.ping, "${r.pingMs} ms")
        line(t.jitter, "${r.jitterMs} ms")
        if (r.pingMin > 0) line(t.pingMin, "${r.pingMin} ms")
        if (r.pingAvg > 0) line(t.pingAvg, "${r.pingAvg} ms")
        if (r.pingMax > 0) line(t.pingMax, "${r.pingMax} ms")
        if (r.durationMs > 0L) line(t.totalTime, "${r.durationMs / 100 / 10.0} s")
        if (r.ssid.isNotBlank() || r.bssid.isNotBlank()) {
            appendLine()
            appendLine(t.connectionAtTest)
            line(t.networkName, r.ssid)
            line("BSSID", r.bssid)
            line(t.band, r.band)
            if (r.channel > 0) line(t.channel, "${r.channel}")
            if (r.rssi != 0) line(t.strength, "${r.rssi} dBm")
            if (r.linkMbps > 0) line(t.linkSpeed, "${r.linkMbps} Mbps")
            line(t.wifiStandard, r.standard)
        }
    }

fun speedHistoryText(
    list: List<SpeedResult>,
    u: UnitPrefs,
    t: Strings,
): String = list.joinToString("\n\n") { speedResultText(it, u, t) }

fun speedHistoryCsv(list: List<SpeedResult>): String =
    buildString {
        appendLine(
            row(
                "Date (local)",
                "Date (UTC)",
                "Epoch (ms)",
                "Server",
                "Server host",
                "Server location",
                "Public IP",
                "Download (Mbps)",
                "Upload (Mbps)",
                "Download peak",
                "Upload peak",
                "Download bytes",
                "Upload bytes",
                "Ping (ms)",
                "Jitter (ms)",
                "Ping min",
                "Ping avg",
                "Ping max",
                "Duration (ms)",
                "Network",
                "BSSID",
                "Band",
                "Channel",
                "Signal (dBm)",
                "Link (Mbps)",
                "Standard",
            ),
        )
        list.forEach { r ->
            appendLine(
                row(
                    formatFullDateTime(r.ts),
                    isoUtc(r.ts),
                    r.ts,
                    r.server,
                    r.serverHost,
                    r.serverColo,
                    r.publicIp,
                    r.down,
                    r.up,
                    r.downPeak,
                    r.upPeak,
                    r.downBytes,
                    r.upBytes,
                    r.pingMs,
                    r.jitterMs,
                    r.pingMin,
                    r.pingAvg,
                    r.pingMax,
                    r.durationMs,
                    r.ssid,
                    r.bssid,
                    r.band,
                    r.channel,
                    r.rssi,
                    r.linkMbps,
                    r.standard,
                ),
            )
        }
    }

fun speedHistoryJson(list: List<SpeedResult>): String =
    prettyJson.encodeToString(kotlinx.serialization.builtins.ListSerializer(SpeedResult.serializer()), list)

private val prettyJson =
    kotlinx.serialization.json.Json {
        prettyPrint = true
        encodeDefaults = true
    }

/** Full machine readable dump of every field of every network (for audits and reports). */
fun networksJson(list: List<WifiNetwork>): String =
    prettyJson.encodeToString(kotlinx.serialization.builtins.ListSerializer(WifiNetwork.serializer()), list)
