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
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot

class LocalPos(
    val x: Float,
    val y: Float,
)

/** A floor plan image whose real width is known, so every position is in true metres. */
class FloorPlan(
    val name: String,
    val bytes: ByteArray,
    val aspect: Float,
    val widthM: Float,
) {
    val heightM: Float get() = widthM * aspect
}

@Serializable
class HeatmapProject(
    val version: Int = 1,
    val app: String = "signalio-heatmap",
    val createdTs: Long = 0L,
    val planName: String = "",
    val planWidthM: Float = 0f,
    val planAspect: Float = 0f,
    val planBase64: String = "",
    val points: List<HeatmapPoint> = emptyList(),
    val apNames: Map<String, String> = emptyMap(),
    val target: String? = null,
)

@OptIn(ExperimentalEncodingApi::class)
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
    val plan = MutableStateFlow<FloorPlan?>(null)

    /** bssid -> ssid of every access point heard during the survey (for exports). */
    val apNames = MutableStateFlow<Map<String, String>>(emptyMap())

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
        // With a floor plan the user places points by hand: GPS can't be mapped onto the plan.
        if (plan.value != null) return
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

    /** Records every access point heard right now at ([x], [y]) so any AP can be viewed afterwards. */
    fun addAt(
        x: Float,
        y: Float,
    ) {
        val nets = repo.latest.value.networks
        if (nets.isEmpty()) return
        val readings = nets.associate { it.bssid to it.rssi }
        val shown = target.value?.let { readings[it] } ?: nets.maxOf { it.rssi }
        apNames.value = apNames.value + nets.associate { it.bssid to it.ssid }
        points.value = points.value + HeatmapPoint(x, y, shown, readings, currentTimeMs())
    }

    fun markHere() {
        position.value?.let { addAt(it.x, it.y) }
    }

    fun toggleRecording() {
        recording.value = !recording.value
    }

    /** Switching the AP only changes the view: all readings are kept. */
    fun select(bssid: String?) {
        target.value = bssid
    }

    fun undo() {
        points.value = points.value.dropLast(1)
    }

    /** Deletes the measurement closest to ([x], [y]) if it is within [radiusM]. */
    fun removeNear(
        x: Float,
        y: Float,
        radiusM: Float,
    ) {
        val nearest = points.value.minByOrNull { hypot(it.x - x, it.y - y) } ?: return
        if (hypot(nearest.x - x, nearest.y - y) <= radiusM) points.value = points.value - nearest
    }

    fun clear() {
        points.value = emptyList()
        origin.value = null
        position.value = null
        accuracy.value = null
        apNames.value = emptyMap()
    }

    fun setPlan(p: FloorPlan?) {
        plan.value = p
        points.value = emptyList()
        position.value = null
        accuracy.value = null
        recording.value = false
    }

    /** Changes the plan's real width and rescales existing points so they stay on the same spot of the plan. */
    fun setPlanWidth(widthM: Float) {
        val p = plan.value ?: return
        val k = widthM / p.widthM
        plan.value = FloorPlan(p.name, p.bytes, p.aspect, widthM)
        points.value = points.value.map { it.copy(x = it.x * k, y = it.y * k) }
    }

    fun exportProject(): String {
        val p = plan.value
        return Json {
            prettyPrint = true
            encodeDefaults = true
        }.encodeToString(
            HeatmapProject(
                createdTs = currentTimeMs(),
                planName = p?.name.orEmpty(),
                planWidthM = p?.widthM ?: 0f,
                planAspect = p?.aspect ?: 0f,
                planBase64 = p?.let { Base64.encode(it.bytes) }.orEmpty(),
                points = points.value,
                apNames = apNames.value,
                target = target.value,
            ),
        )
    }

    /** Loads a project saved by [exportProject]; returns false if the file is not a valid project. */
    fun importProject(json: String): Boolean {
        val pr =
            runCatching { Json { ignoreUnknownKeys = true }.decodeFromString<HeatmapProject>(json) }.getOrNull()
                ?: return false
        if (pr.app != "signalio-heatmap") return false
        val bytes = if (pr.planBase64.isBlank()) null else runCatching { Base64.decode(pr.planBase64) }.getOrNull()
        plan.value =
            if (bytes != null &&
                pr.planWidthM > 0f &&
                pr.planAspect > 0f
            ) {
                FloorPlan(pr.planName, bytes, pr.planAspect, pr.planWidthM)
            } else {
                null
            }
        points.value = pr.points
        apNames.value = pr.apNames
        target.value = pr.target
        position.value = null
        recording.value = false
        return true
    }

    private fun currentTimeMs(): Long =
        kotlin.time.Clock.System
            .now()
            .toEpochMilliseconds()

    private companion object {
        const val MIN_SPACING_M = 1.5f
    }
}
