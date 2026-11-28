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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HeatmapEngineTest {
    private val unit = Bounds(0f, 0f, 1f, 1f)

    @Test fun singlePointFillsGrid() {
        val g = HeatmapEngine().interpolate(listOf(HeatmapPoint(0.5f, 0.5f, -60)), unit, 4, 4)
        assertTrue(g.dbm.all { it == -60f })
    }

    @Test fun nearerPointDominates() {
        val pts = listOf(HeatmapPoint(0f, 1f, -40), HeatmapPoint(1f, 0f, -90))
        val g = HeatmapEngine().interpolate(pts, unit, 10, 10)
        assertTrue(g.dbm[0] > g.dbm[99])
        assertEquals(100, g.dbm.size)
    }
}
