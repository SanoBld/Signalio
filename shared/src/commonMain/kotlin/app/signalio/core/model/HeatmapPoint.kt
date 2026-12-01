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

/** One measurement: position in metres plus the RSSI of every access point heard there (bssid -> dBm). */
@kotlinx.serialization.Serializable
data class HeatmapPoint(
    val x: Float,
    val y: Float,
    val rssi: Int,
    val readings: Map<String, Int> = emptyMap(),
    val ts: Long = 0L,
) {
    /** Signal of [bssid] at this point, or null if it was not heard here. */
    fun valueOf(bssid: String?): Int? = if (bssid == null) rssi else readings[bssid]
}
