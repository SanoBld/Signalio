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

/** Uses the legacy `airport` binary (removed on recent macOS: returns empty, UI should explain). */
class MacosAirportScanner : WifiScanner {
    private val airport = "/System/Library/PrivateFrameworks/Apple80211.framework/Versions/Current/Resources/airport"
    override val isSupported = true
    override suspend fun requestPermissions() = true

    override fun scans(intervalMs: Long): Flow<ScanSnapshot> = flow {
        while (true) {
            val now = System.currentTimeMillis()
            emit(ScanSnapshot(parse(runCommand(airport, "-s"), now), now))
            delay(intervalMs)
        }
    }

    companion object {
        fun parse(out: String, now: Long): List<WifiNetwork> = out.lineSequence().drop(1).mapNotNull { line ->
            val m = Regex("^\\s*(.+?)\\s+((?:[0-9a-f]{1,2}:){5}[0-9a-f]{1,2})\\s+(-\\d+)\\s+(\\d+)").find(line) ?: return@mapNotNull null
            val ch = m.groupValues[4].toInt()
            val mhz = if (ch <= 14) 2407 + ch * 5 else 5000 + ch * 5
            WifiNetwork(m.groupValues[1], m.groupValues[2], m.groupValues[3].toInt(), mhz, ch, Channels.bandOf(mhz), timestampMs = now)
        }.toList()
    }
}
