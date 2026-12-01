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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

/** Uses the legacy `airport` binary (removed on recent macOS: returns empty, UI should explain). */
class MacosAirportScanner : WifiScanner {
    private val airport = "/System/Library/PrivateFrameworks/Apple80211.framework/Versions/Current/Resources/airport"
    override val isSupported = true

    override suspend fun requestPermissions() = true

    override fun scans(intervalMs: Long): Flow<ScanSnapshot> =
        flow {
            while (true) {
                val now = System.currentTimeMillis()
                var nets =
                    if (java.io.File(airport).exists()) {
                        parse(
                            withContext(Dispatchers.IO) {
                                runCommand(airport, "-s")
                            },
                            now,
                        )
                    } else {
                        emptyList()
                    }
                if (nets.isEmpty()) {
                    nets =
                        parseProfiler(
                            withContext(Dispatchers.IO) {
                                runCommand("/usr/sbin/system_profiler", "SPAirPortDataType", "-json")
                            },
                            now,
                        )
                }
                emit(ScanSnapshot(nets, now))
                delay(intervalMs.coerceAtLeast(MIN_SCAN_GAP_MS))
            }
        }

    companion object {
        /**
         * macOS 14.4+ removed `airport`; `system_profiler` still lists nearby networks (no BSSID, so a stable
         * pseudo-id is derived from name + channel; names may read "<redacted>" without Location permission).
         */
        fun parseProfiler(
            json: String,
            now: Long,
        ): List<WifiNetwork> =
            runCatching {
                val root =
                    kotlinx.serialization.json.Json
                        .parseToJsonElement(json) as kotlinx.serialization.json.JsonObject
                val ifaces =
                    (root["SPAirPortDataType"] as kotlinx.serialization.json.JsonArray).flatMap {
                        ((it as kotlinx.serialization.json.JsonObject)["spairport_airport_interfaces"] as? kotlinx.serialization.json.JsonArray)
                            .orEmpty()
                    }
                ifaces
                    .flatMap { itf ->
                        val o = itf as kotlinx.serialization.json.JsonObject
                        val cur =
                            (o["spairport_current_network_information"] as? kotlinx.serialization.json.JsonObject)
                                ?.let {
                                    listOf(it)
                                }.orEmpty()
                        val others =
                            (o["spairport_airport_other_local_wireless_networks"] as? kotlinx.serialization.json.JsonArray)
                                .orEmpty()
                                .mapNotNull { it as? kotlinx.serialization.json.JsonObject }
                        (cur + others).mapNotNull { n -> profilerNetwork(n, now) }
                    }.distinctBy { it.bssid }
            }.getOrDefault(emptyList())

        private fun profilerNetwork(
            n: kotlinx.serialization.json.JsonObject,
            now: Long,
        ): WifiNetwork? {
            fun str(k: String) = (n[k] as? kotlinx.serialization.json.JsonPrimitive)?.content.orEmpty()
            val name = str("_name")
            val ch =
                Regex("^(\\d+)")
                    .find(str("spairport_network_channel"))
                    ?.groupValues
                    ?.get(1)
                    ?.toIntOrNull()
                    ?: return null
            val rssi =
                Regex("(-\\d+)")
                    .find(str("spairport_signal_noise"))
                    ?.groupValues
                    ?.get(1)
                    ?.toIntOrNull() ?: return null
            val ghz =
                str("spairport_network_channel").let {
                    if ("6GHz" in it) {
                        6
                    } else if ("5GHz" in it) {
                        5
                    } else {
                        2
                    }
                }
            val mhz =
                when (ghz) {
                    6 -> 5950 + ch * 5
                    5 -> 5000 + ch * 5
                    else ->
                        if (ch ==
                            14
                        ) {
                            2484
                        } else {
                            2407 + ch * 5
                        }
                }
            val h =
                (name + ch)
                    .hashCode()
                    .toUInt()
                    .toString(16)
                    .padStart(8, '0')
            val pseudo = "02:00:" + h.chunked(2).joinToString(":") + ":" + ch.toString(16).padStart(2, '0')
            val sec = str("spairport_security_mode").removePrefix("spairport_security_mode_").replace('_', ' ')
            return WifiNetwork(
                name
                    .takeIf {
                        !it.startsWith("<")
                    }.orEmpty(),
                pseudo,
                rssi,
                mhz,
                ch,
                Channels.bandOf(mhz),
                timestampMs = now,
                security = sec,
            )
        }

        fun parse(
            out: String,
            now: Long,
        ): List<WifiNetwork> =
            out
                .lineSequence()
                .drop(1)
                .mapNotNull { line ->
                    val m =
                        Regex("^\\s*(.+?)\\s+((?:[0-9a-f]{1,2}:){5}[0-9a-f]{1,2})\\s+(-\\d+)\\s+(\\d+)").find(line)
                            ?: return@mapNotNull null
                    val ch = m.groupValues[4].toInt()
                    val mhz = if (ch <= 14) 2407 + ch * 5 else 5000 + ch * 5
                    WifiNetwork(
                        m.groupValues[1],
                        m.groupValues[2],
                        m.groupValues[3].toInt(),
                        mhz,
                        ch,
                        Channels.bandOf(mhz),
                        timestampMs = now,
                    )
                }.toList()
    }
}
