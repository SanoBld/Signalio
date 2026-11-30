package app.signalio.data

import app.signalio.core.model.HeatmapPoint
import app.signalio.core.util.fixed
import app.signalio.data.heatmap.Bounds
import app.signalio.data.heatmap.HeatmapEngine
import app.signalio.data.heatmap.coverageLevel
import app.signalio.data.heatmap.heatStats
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.MemoryStore
import app.signalio.data.prefs.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BackupAndHeatmapTest {
    @Test
    fun backupRoundTrip() {
        val a = AppSettings(MemoryStore())
        a.themeMode.value = ThemeMode.DARK
        a.scanIntervalSec.value = 9
        val json = a.exportBackup(includeHistory = false)
        val b = AppSettings(MemoryStore())
        assertEquals(2, b.importBackup(json))
        assertEquals(ThemeMode.DARK, b.themeMode.value)
        assertEquals(9, b.scanIntervalSec.value)
        assertEquals(-1, b.importBackup("{not json"))
    }

    @Test
    fun fixedDecimals() {
        assertEquals("3.0", fixed(3f, 1))
        assertEquals("-2.50", fixed(-2.5f, 2))
        assertEquals("7", fixed(7.4f, 0))
    }

    @Test
    fun coverageAndStats() {
        assertEquals(2, coverageLevel(-60f, -67))
        assertEquals(1, coverageLevel(-72f, -67))
        assertEquals(0, coverageLevel(-85f, -67))
        val pts = listOf(HeatmapPoint(1f, 1f, -50), HeatmapPoint(9f, 5f, -80))
        val grid = HeatmapEngine().interpolate(pts, Bounds(0f, 0f, 10f, 6f), 20, 12)
        val s = heatStats(pts, grid, -67, 20f)
        assertEquals(-65, s.avg)
        assertEquals(-80, s.min)
        assertTrue(s.coveragePct in 1..99)
    }
}
