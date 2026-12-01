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
package app.signalio.data.location

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class GeoFix(
    val latitude: Double,
    val longitude: Double,
    val accuracyM: Float,
)

interface LocationProvider {
    val isSupported: Boolean

    fun isAvailable(): Boolean

    fun locations(): Flow<GeoFix>
}

class NoLocationProvider : LocationProvider {
    override val isSupported = false

    override fun isAvailable() = false

    override fun locations(): Flow<GeoFix> = emptyFlow()
}
