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
package app.signalio.domain.analysis

import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork

enum class Severity { INFO, WARNING }

enum class InsightKind { OPEN, WEAK_SECURITY, WEAK_CONNECTION, CROWDED, OVERLAP, HIDDEN, MULTIBAND }

data class Insight(
    val severity: Severity,
    val kind: InsightKind,
    val a: String = "",
    val b: String = "",
    val n: Int = 0,
)

/** Simple diagnostics inspired by the issue checks of WaveScope (MIT) and WiFiAnalyzer. */
class InsightEngine {
    fun analyze(
        networks: List<WifiNetwork>,
        connectedBssid: String?,
    ): List<Insight> {
        val out = mutableListOf<Insight>()
        networks.filter { it.security.equals("Open", true) && it.ssid.isNotBlank() }.take(3).forEach {
            out += Insight(Severity.WARNING, InsightKind.OPEN, it.ssid)
        }
        networks.filter { it.security == "WEP" || it.security == "WPA" }.take(3).forEach {
            out += Insight(Severity.WARNING, InsightKind.WEAK_SECURITY, it.ssid.ifBlank { it.bssid }, it.security)
        }
        val me = networks.firstOrNull { it.bssid.equals(connectedBssid, true) }
        if (me != null) {
            if (me.rssi < -75) out += Insight(Severity.WARNING, InsightKind.WEAK_CONNECTION, n = me.rssi)
            val sameChannel = networks.count { it.bssid != me.bssid && it.band == me.band && it.channel == me.channel }
            if (sameChannel >=
                3
            ) {
                out += Insight(Severity.INFO, InsightKind.CROWDED, me.channel.toString(), n = sameChannel)
            }
            if (me.band == WifiBand.GHZ_2_4 && me.channel !in listOf(1, 6, 11)) {
                out += Insight(Severity.INFO, InsightKind.OVERLAP, me.channel.toString())
            }
        }
        val hidden = networks.count { it.ssid.isBlank() }
        if (hidden > 0) out += Insight(Severity.INFO, InsightKind.HIDDEN, n = hidden)
        val dual =
            networks.filter { it.ssid.isNotBlank() }.groupBy { it.ssid }.count { e ->
                e.value
                    .map { it.band }
                    .distinct()
                    .size >
                    1
            }
        if (dual > 0) out += Insight(Severity.INFO, InsightKind.MULTIBAND, n = dual)
        return out
    }
}
