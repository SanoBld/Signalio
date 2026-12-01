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
package app.signalio.data.speedtest

import kotlinx.coroutines.flow.Flow

enum class SpeedPhase { IDLE, PING, DOWNLOAD, UPLOAD, DONE }

data class SpeedState(
    val phase: SpeedPhase = SpeedPhase.IDLE,
    val pingMs: Int? = null,
    val jitterMs: Int? = null,
    val downMbps: Float = 0f,
    val upMbps: Float = 0f,
    val error: String? = null,
    val note: String? = null,
    val downSamples: List<Float> = emptyList(),
    val upSamples: List<Float> = emptyList(),
    val finishedAtMs: Long = 0L,
    val pingMinMs: Int? = null,
    val pingMaxMs: Int? = null,
    val pingAvgMs: Int? = null,
    val downPeak: Float = 0f,
    val upPeak: Float = 0f,
    val downBytes: Long = 0L,
    val upBytes: Long = 0L,
    val durationMs: Long = 0L,
    val serverHost: String = "",
    val publicIp: String = "",
    val serverColo: String = "",
)

@kotlinx.serialization.Serializable
data class SpeedResult(
    val ts: Long,
    val server: String,
    val pingMs: Int,
    val jitterMs: Int,
    val down: Float,
    val up: Float,
    // Detailed fields (defaults keep older saved results readable).
    val pingMin: Int = 0,
    val pingMax: Int = 0,
    val pingAvg: Int = 0,
    val downPeak: Float = 0f,
    val upPeak: Float = 0f,
    val downBytes: Long = 0L,
    val upBytes: Long = 0L,
    val durationMs: Long = 0L,
    val serverHost: String = "",
    val serverColo: String = "",
    val publicIp: String = "",
    val ssid: String = "",
    val bssid: String = "",
    val rssi: Int = 0,
    val band: String = "",
    val channel: Int = 0,
    val linkMbps: Int = 0,
    val standard: String = "",
    val downSamples: List<Float> = emptyList(),
    val upSamples: List<Float> = emptyList(),
)

data class SpeedServer(
    val id: String,
    val name: String,
    val location: String,
    val downloadUrl: String,
    val uploadUrl: String? = null,
    val pingUrl: String? = null,
)

object SpeedServers {
    val default =
        SpeedServer(
            "cloudflare",
            "Cloudflare",
            "Global network",
            "https://speed.cloudflare.com/__down?bytes=25000000",
            "https://speed.cloudflare.com/__up",
            "https://speed.cloudflare.com/__down?bytes=0",
        )
    val builtIn =
        listOf(
            default,
            SpeedServer("ovh", "OVHcloud", "France", "https://proof.ovh.net/files/100Mb.dat"),
            SpeedServer("hetzner-nbg", "Hetzner Nuremberg", "Germany", "https://nbg1-speed.hetzner.com/100MB.bin"),
            SpeedServer("hetzner-fsn", "Hetzner Falkenstein", "Germany", "https://fsn1-speed.hetzner.com/100MB.bin"),
            SpeedServer(
                "tele2",
                "Tele2",
                "Sweden",
                "https://speedtest.tele2.net/100MB.zip",
                "https://speedtest.tele2.net/upload.php",
            ),
        )
    val custom = SpeedServer("custom", "Custom server", "Your own URL", "")
    val all = builtIn + custom
}

interface SpeedTest {
    fun run(
        server: SpeedServer,
        durationSec: Int,
    ): Flow<SpeedState>
}
