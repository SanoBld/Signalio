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
import app.signalio.data.location.GeoFix
import app.signalio.data.location.LocationProvider
import app.signalio.data.repository.ScanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot

class LocalPos(val x: Float, val y: Float)

/**
 * Local (metric) heatmap. With GPS the plan follows the phone: x east, y north, in meters from the first fix.
 * Without GPS (desktop, indoors) points are placed by tapping the plan.
 */
class HeatmapState(
    private val repo: ScanRepository,
    val location: LocationProvider,
    private val scope: CoroutineScope,
) {
    val points = MutableStateFlow<List<HeatmapPoint>>(emptyList())
    val target = MutableStateFlow<String?>(null)
    val position = MutableStateFlow<LocalPos?>(null)
    val accuracy = MutableStateFlow<Float?>(null)
    val recording = MutableStateFlow(false)

    val origin = MutableStateFlow<GeoFix?>(null)
    private var job: Job? = null

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch { location.locations().collect { onFix(it) } }
    }

    fun stop() {
        job?.cancel()
        job = null
        recording.value = false
    }

    private fun onFix(f: GeoFix) {
        val o = origin.value ?: f.also { origin.value = it }
        val lat0 = o.latitude * PI / 180.0
        val x = ((f.longitude - o.longitude) * 111_320.0 * cos(lat0)).toFloat()
        val y = ((f.latitude - o.latitude) * 110_540.0).toFloat()
        position.value = LocalPos(x, y)
        accuracy.value = f.accuracyM
        if (recording.value && f.accuracyM <= 25f) {
            val last = points.value.lastOrNull()
            if (last == null || hypot(x - last.x, y - last.y) >= MIN_SPACING_M) addAt(x, y)
        }
    }

    private fun currentRssi(): Int? {
        val nets = repo.latest.value.networks
        val n = target.value?.let { b -> nets.firstOrNull { it.bssid == b } } ?: nets.maxByOrNull { it.rssi }
        return n?.rssi
    }

    fun addAt(x: Float, y: Float) {
        val rssi = currentRssi() ?: return
        points.value = points.value + HeatmapPoint(x, y, rssi)
    }

    fun markHere() {
        position.value?.let { addAt(it.x, it.y) }
    }

    fun toggleRecording() { recording.value = !recording.value }

    fun select(bssid: String?) {
        target.value = bssid
        points.value = emptyList()
    }

    fun undo() { points.value = points.value.dropLast(1) }

    fun clear() {
        points.value = emptyList()
        origin.value = null
        position.value = null
        accuracy.value = null
    }

    private companion object {
        const val MIN_SPACING_M = 1.5f
    }
}
