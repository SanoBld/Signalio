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

import app.signalio.core.model.ConnectionInfo
import app.signalio.core.model.ScanSnapshot
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Channels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class WindowsNetshScanner : WifiScanner {
    override val isSupported = true

    override suspend fun requestPermissions() = runCommand("netsh", "wlan", "show", "drivers").isNotBlank()

    override fun scans(intervalMs: Long): Flow<ScanSnapshot> =
        flow {
            while (true) {
                // The two commands are independent: run them in parallel to halve the scan latency.
                val (out, ifaces) =
                    withContext(Dispatchers.IO) {
                        coroutineScope {
                            val nets = async { runCommand("netsh", "wlan", "show", "networks", "mode=bssid") }
                            val itf = async { runCommand("netsh", "wlan", "show", "interfaces") }
                            nets.await() to itf.await()
                        }
                    }
                val now = System.currentTimeMillis()
                val conn = parseConnection(ifaces)
                emit(ScanSnapshot(parse(out, now), now, conn?.bssid?.ifBlank { null }, conn))
                delay(intervalMs.coerceAtLeast(MIN_SCAN_GAP_MS))
            }
        }

    companion object {
        fun parseConnection(out: String): ConnectionInfo? {
            var ssid = ""
            var bssid = ""
            var standard = ""
            var auth = ""
            var channel: Int? = null
            var rx: Int? = null
            var tx: Int? = null
            var pct: Int? = null
            for (raw in out.lines()) {
                val l = raw.trim()
                val key = l.substringBefore(":").trim().lowercase()
                val v = l.substringAfter(":", "").trim()
                when {
                    key == "ssid" -> ssid = v
                    key == "bssid" -> bssid = v.lowercase()
                    key.startsWith("radio") || key.startsWith("type de radio") -> standard = v
                    key.startsWith("authentication") || key.startsWith("authentification") -> auth = v
                    key == "channel" || key == "canal" -> channel = v.toIntOrNull()
                    key.startsWith("receive") || key.startsWith("vitesse de r") ->
                        rx =
                            v.substringBefore(" ").toDoubleOrNull()?.toInt()
                    key.startsWith("transmit") || key.startsWith("vitesse de t") ->
                        tx =
                            v.substringBefore(" ").toDoubleOrNull()?.toInt()
                    key == "signal" -> pct = v.trimEnd('%').trim().toIntOrNull()
                }
            }
            if (ssid.isBlank() && bssid.isBlank()) return null
            val mhz = channel?.let { if (it <= 14) 2407 + it * 5 else 5000 + it * 5 }
            return ConnectionInfo(
                ssid = ssid,
                bssid = bssid,
                rssi = pct?.let { it / 2 - 100 },
                frequencyMhz = mhz,
                channel = channel,
                linkSpeedMbps = rx ?: tx,
                txMbps = tx,
                rxMbps = rx,
                standard = standard,
                security = auth,
                ip = localIpv4(),
            )
        }

        // Works for EN/FR output: relies on line order and numeric content rather than labels.
        fun parse(
            out: String,
            now: Long,
        ): List<WifiNetwork> {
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
                        res +=
                            WifiNetwork(
                                ssid,
                                bssid,
                                signal / 2 - 100,
                                mhz,
                                ch,
                                Channels.bandOf(mhz),
                                security = security,
                                standard = standard,
                                timestampMs = now,
                            )
                    }
                }
            }
            return res
        }
    }
}
