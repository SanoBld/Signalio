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
import kotlin.math.pow
import kotlin.math.sqrt

class Bounds(
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float,
) {
    val width: Float get() = maxX - minX
    val height: Float get() = maxY - minY
}

/** dbm and nearest (distance to the closest sample, in plan units) per cell, row-major from the top. */
class HeatGrid(
    val cols: Int,
    val rows: Int,
    val dbm: FloatArray,
    val nearest: FloatArray,
)

/** Inverse-distance-weighted interpolation on a metric plan. Concept inspired by wifi-heatmapper (MIT). */
class HeatmapEngine {
    fun interpolate(
        points: List<HeatmapPoint>,
        bounds: Bounds,
        cols: Int,
        rows: Int,
        power: Float = 2f,
    ): HeatGrid {
        val dbm = FloatArray(cols * rows) { Float.NaN }
        val nearest = FloatArray(cols * rows) { Float.MAX_VALUE }
        if (points.isEmpty()) return HeatGrid(cols, rows, dbm, nearest)
        for (r in 0 until rows) {
            val y = bounds.maxY - (r + 0.5f) / rows * bounds.height
            for (c in 0 until cols) {
                val x = bounds.minX + (c + 0.5f) / cols * bounds.width
                var wSum = 0f
                var vSum = 0f
                var minD2 = Float.MAX_VALUE
                var exact = Float.NaN
                for (p in points) {
                    val dx = x - p.x
                    val dy = y - p.y
                    val d2 = dx * dx + dy * dy
                    if (d2 < minD2) minD2 = d2
                    if (d2 < 1e-6f) {
                        exact = p.rssi.toFloat()
                        break
                    }
                    val w = 1f / d2.pow(power / 2f)
                    wSum += w
                    vSum += w * p.rssi
                }
                val i = r * cols + c
                dbm[i] = if (!exact.isNaN()) exact else vSum / wSum
                nearest[i] = sqrt(minD2)
            }
        }
        return HeatGrid(cols, rows, dbm, nearest)
    }
}
