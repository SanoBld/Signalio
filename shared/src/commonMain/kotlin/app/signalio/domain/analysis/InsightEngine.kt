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

data class Insight(val severity: Severity, val title: String, val detail: String)

/** Simple diagnostics inspired by the issue checks of WaveScope (MIT) and WiFiAnalyzer. */
class InsightEngine {
    fun analyze(networks: List<WifiNetwork>, connectedBssid: String?): List<Insight> {
        val out = mutableListOf<Insight>()
        networks.filter { it.security.equals("Open", true) && it.ssid.isNotBlank() }.take(3).forEach {
            out += Insight(Severity.WARNING, "Open network: ${it.ssid}", "No encryption: traffic can be read by others.")
        }
        networks.filter { it.security == "WEP" || it.security == "WPA" }.take(3).forEach {
            out += Insight(Severity.WARNING, "Weak security: ${it.ssid.ifBlank { it.bssid }}", "Uses ${it.security}. WPA2 or WPA3 is recommended.")
        }
        val me = networks.firstOrNull { it.bssid.equals(connectedBssid, true) }
        if (me != null) {
            if (me.rssi < -75) {
                out += Insight(Severity.WARNING, "Weak connection", "Your signal is ${me.rssi} dBm. Move closer to the router.")
            }
            val sameChannel = networks.count { it.bssid != me.bssid && it.band == me.band && it.channel == me.channel }
            if (sameChannel >= 3) {
                out += Insight(Severity.INFO, "Crowded channel", "$sameChannel other networks use channel ${me.channel}. Try the Rating tab.")
            }
            if (me.band == WifiBand.GHZ_2_4 && me.channel !in listOf(1, 6, 11)) {
                out += Insight(Severity.INFO, "Overlapping channel", "Channel ${me.channel} overlaps its neighbours. Channels 1, 6 and 11 do not.")
            }
        }
        val hidden = networks.count { it.ssid.isBlank() }
        if (hidden > 0) out += Insight(Severity.INFO, "Hidden networks", "$hidden networks do not broadcast a name.")
        val dual = networks.filter { it.ssid.isNotBlank() }.groupBy { it.ssid }.count { e -> e.value.map { it.band }.distinct().size > 1 }
        if (dual > 0) out += Insight(Severity.INFO, "Multi-band networks", "$dual networks are available on several bands.")
        return out
    }
}
