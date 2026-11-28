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
package app.signalio.data.heatmap

import app.signalio.core.model.HeatmapPoint
import app.signalio.data.repository.ScanRepository
import kotlinx.coroutines.flow.MutableStateFlow

class HeatmapState(private val repo: ScanRepository) {
    val points = MutableStateFlow<List<HeatmapPoint>>(emptyList())
    val target = MutableStateFlow<String?>(null)

    fun select(bssid: String?) {
        target.value = bssid
        points.value = emptyList()
    }

    fun addPoint(x: Float, y: Float) {
        val nets = repo.latest.value.networks
        val n = target.value?.let { b -> nets.firstOrNull { it.bssid == b } } ?: nets.maxByOrNull { it.rssi } ?: return
        points.value = points.value + HeatmapPoint(x, y, n.rssi)
    }

    fun undo() { points.value = points.value.dropLast(1) }
    fun clear() { points.value = emptyList() }
}
