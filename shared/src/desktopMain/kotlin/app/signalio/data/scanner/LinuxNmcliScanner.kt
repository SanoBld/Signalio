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

class LinuxNmcliScanner : WifiScanner {
    override val isSupported = true
    override suspend fun requestPermissions() = true

    override fun scans(intervalMs: Long): Flow<ScanSnapshot> = flow {
        while (true) {
            val out = runCommand("nmcli", "-t", "-f", "SSID,BSSID,FREQ,SIGNAL,SECURITY", "dev", "wifi", "list", "--rescan", "yes")
            emit(ScanSnapshot(parse(out, System.currentTimeMillis()), System.currentTimeMillis()))
            delay(intervalMs)
        }
    }

    companion object {
        /** nmcli -t escapes ':' inside fields as '\:' */
        fun parse(out: String, now: Long): List<WifiNetwork> = out.lineSequence().mapNotNull { line ->
            val f = line.split(Regex("(?<!\\):")).map { it.replace("\\:", ":") }
            if (f.size < 5) return@mapNotNull null
            val mhz = f[2].filter { it.isDigit() }.toIntOrNull() ?: return@mapNotNull null
            val pct = f[3].toIntOrNull() ?: 0
            WifiNetwork(
                ssid = f[0], bssid = f[1], rssi = pct / 2 - 100, frequencyMhz = mhz,
                channel = Channels.channelOf(mhz), band = Channels.bandOf(mhz),
                security = f[4].ifBlank { "Open" }, timestampMs = now,
            )
        }.toList()
    }
}
