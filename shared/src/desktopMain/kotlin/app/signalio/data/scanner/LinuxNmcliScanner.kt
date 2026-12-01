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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class LinuxNmcliScanner : WifiScanner {
    override val isSupported = true

    override suspend fun requestPermissions() = runCommand("nmcli", "-v").isNotBlank()

    override fun scans(intervalMs: Long): Flow<ScanSnapshot> =
        flow {
            while (true) {
                val out =
                    withContext(Dispatchers.IO) {
                        runCommand(
                            "nmcli",
                            "-t",
                            "-f",
                            "IN-USE,SSID,BSSID,FREQ,SIGNAL,SECURITY,RATE",
                            "dev",
                            "wifi",
                            "list",
                            "--rescan",
                            "yes",
                        )
                    }
                val now = System.currentTimeMillis()
                val conn = parseConnection(out)
                emit(ScanSnapshot(parse(out, now), now, conn?.bssid?.ifBlank { null }, conn))
                delay(intervalMs.coerceAtLeast(MIN_SCAN_GAP_MS))
            }
        }

    companion object {
        /** nmcli -t escapes ':' inside fields as '\:'. Fields: IN-USE,SSID,BSSID,FREQ,SIGNAL,SECURITY,RATE */
        private fun fields(line: String): List<String> = line.split(Regex("(?<!\\\\):")).map { it.replace("\\:", ":") }

        fun parse(
            out: String,
            now: Long,
        ): List<WifiNetwork> =
            out
                .lineSequence()
                .mapNotNull { line ->
                    val f = fields(line)
                    if (f.size < 6) return@mapNotNull null
                    val mhz = f[3].filter { it.isDigit() }.toIntOrNull() ?: return@mapNotNull null
                    val pct = f[4].toIntOrNull() ?: 0
                    WifiNetwork(
                        ssid = f[1],
                        bssid = f[2].lowercase(),
                        rssi = pct / 2 - 100,
                        frequencyMhz = mhz,
                        channel = Channels.channelOf(mhz),
                        band = Channels.bandOf(mhz),
                        security = f[5].ifBlank { "Open" },
                        timestampMs = now,
                    )
                }.toList()

        fun parseConnection(out: String): ConnectionInfo? {
            for (line in out.lineSequence()) {
                val f = fields(line)
                if (f.size < 6 || f[0].trim() != "*") continue
                val mhz = f[3].filter { it.isDigit() }.toIntOrNull()
                val rate = f.getOrNull(6)?.filter { it.isDigit() }?.toIntOrNull()
                return ConnectionInfo(
                    ssid = f[1],
                    bssid = f[2].lowercase(),
                    rssi = (f[4].toIntOrNull() ?: 0) / 2 - 100,
                    frequencyMhz = mhz,
                    channel = mhz?.let { Channels.channelOf(it) },
                    linkSpeedMbps = rate,
                    security = f[5].ifBlank { "Open" },
                    ip = localIpv4(),
                )
            }
            return null
        }
    }
}
