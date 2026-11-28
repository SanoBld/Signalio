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
package app.signalio.data.scanner

import app.signalio.core.model.ScanSnapshot
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Channels
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WindowsNetshScanner : WifiScanner {
    override val isSupported = true
    override suspend fun requestPermissions() = true

    override fun scans(intervalMs: Long): Flow<ScanSnapshot> = flow {
        while (true) {
            val out = runCommand("netsh", "wlan", "show", "networks", "mode=bssid")
            emit(ScanSnapshot(parse(out, System.currentTimeMillis()), System.currentTimeMillis()))
            delay(intervalMs)
        }
    }

    companion object {
        // Works for EN/FR output: relies on line order and numeric content rather than labels.
        fun parse(out: String, now: Long): List<WifiNetwork> {
            val res = mutableListOf<WifiNetwork>()
            var ssid = ""
            var security = ""
            var bssid = ""
            var standard = ""
            var signal = 0
            fun value(l: String) = l.substringAfter(":", "").trim()
            for (raw in out.lines()) {
                val l = raw.trim()
                val key = l.substringBefore(":").trim().lowercase()
                when {
                    Regex("^ssid \\d+").containsMatchIn(key) -> ssid = value(l)
                    key.startsWith("auth") -> security = value(l)
                    key.startsWith("bssid") -> bssid = l.substringAfter(":").trim()
                    key.startsWith("radio") || key.startsWith("type de radio") -> standard = value(l)
                    key.startsWith("signal") -> signal = value(l).trimEnd('%').trim().toIntOrNull() ?: 0
                    key == "channel" || key == "canal" -> {
                        val ch = value(l).toIntOrNull() ?: continue
                        val mhz = if (ch <= 14) 2407 + ch * 5 else 5000 + ch * 5
                        res += WifiNetwork(
                            ssid, bssid, signal / 2 - 100, mhz, ch, Channels.bandOf(mhz),
                            security = security, standard = standard, timestampMs = now,
                        )
                    }
                }
            }
            return res
        }
    }
}
