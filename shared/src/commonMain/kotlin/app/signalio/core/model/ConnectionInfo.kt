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

data class ConnectionInfo(
    val ssid: String = "",
    val bssid: String = "",
    val rssi: Int? = null,
    val frequencyMhz: Int? = null,
    val channel: Int? = null,
    val linkSpeedMbps: Int? = null,
    val txMbps: Int? = null,
    val rxMbps: Int? = null,
    val standard: String = "",
    val security: String = "",
    val ip: String = "",
    val gateway: String = "",
    val dns: String = "",
)
