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
package app.signalio.core.model

import kotlinx.serialization.Serializable

@Serializable
data class WifiNetwork(
    val ssid: String,
    val bssid: String,
    val rssi: Int,
    val frequencyMhz: Int,
    val channel: Int,
    val band: WifiBand,
    val width: ChannelWidth = ChannelWidth.MHZ_20,
    val security: String = "",
    val vendor: String = "",
    val timestampMs: Long = 0L,
    val capabilities: String = "",
    val standard: String = "",
    val centerFreq0: Int = 0,
    val centerFreq1: Int = 0,
)
