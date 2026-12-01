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
import app.signalio.core.util.fixed
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.math.max
import kotlin.math.roundToInt

/** Default minimum level (dBm) considered "good coverage" (common Wi-Fi design target). */
const val DEFAULT_COVERAGE_DBM = -67

class HeatStats(
    val count: Int,
    val avg: Int,
    val min: Int,
    val max: Int,
    val coveragePct: Int,
)

/** Metric bounds of the surveyed area: the plan when there is one, otherwise the points with a margin. */
fun heatBounds(
    points: List<HeatmapPoint>,
    pos: LocalPos?,
    plan: FloorPlan?,
): Bounds {
    if (plan != null) return Bounds(0f, 0f, plan.widthM, plan.heightM)
    val xs = points.map { it.x } + listOfNotNull(pos?.x)
    val ys = points.map { it.y } + listOfNotNull(pos?.y)
    if (xs.isEmpty()) return Bounds(0f, 0f, 20f, 12f)
    var minX = xs.min() - 3f
    var maxX = xs.max() + 3f
    var minY = ys.min() - 3f
    var maxY = ys.max() + 3f
    if (maxX - minX < 20f) {
        val c = (minX + maxX) / 2f
        minX = c - 10f
        maxX = c + 10f
    }
    if (maxY - minY < 12f) {
        val c = (minY + maxY) / 2f
        minY = c - 6f
        maxY = c + 6f
    }
    return Bounds(minX, minY, maxX, maxY)
}

/** Points that actually heard [bssid] (null = strongest AP at capture time), as plain value points. */
fun valuePoints(
    points: List<HeatmapPoint>,
    bssid: String?,
): List<HeatmapPoint> = points.mapNotNull { p -> p.valueOf(bssid)?.let { HeatmapPoint(p.x, p.y, it) } }

/** Distance (m) within which interpolated cells are trusted; beyond it they fade out. */
fun trustRadius(b: Bounds): Float = (b.width / 10f).coerceIn(4f, 12f)

fun gridFor(
    engine: HeatmapEngine,
    pts: List<HeatmapPoint>,
    b: Bounds,
    cols: Int = 72,
): HeatGrid {
    val rows = max(8, (cols * b.height / b.width).roundToInt())
    return engine.interpolate(pts, b, cols, rows)
}

fun heatStats(
    pts: List<HeatmapPoint>,
    grid: HeatGrid?,
    thresholdDbm: Int,
    radius: Float,
): HeatStats {
    if (pts.isEmpty() || grid == null) return HeatStats(0, 0, 0, 0, 0)
    var near = 0
    var ok = 0
    for (i in grid.dbm.indices) {
        if (grid.nearest[i] <= radius) {
            near++
            if (grid.dbm[i] >= thresholdDbm) ok++
        }
    }
    return HeatStats(
        pts.size,
        pts.map { it.rssi }.average().roundToInt(),
        pts.minOf { it.rssi },
        pts.maxOf { it.rssi },
        if (near ==
            0
        ) {
            0
        } else {
            ok * 100 / near
        },
    )
}

/** 2 = meets the threshold, 1 = within 10 dB below it, 0 = below. */
fun coverageLevel(
    dbm: Float,
    thresholdDbm: Int,
): Int =
    if (dbm >=
        thresholdDbm
    ) {
        2
    } else if (dbm >= thresholdDbm - 10) {
        1
    } else {
        0
    }

private fun mix(
    a: Int,
    b: Int,
    t: Float,
) = (a + (b - a) * t).roundToInt().coerceIn(0, 255)

/** Hex colour matching the in-app red -> amber -> green signal scale. */
fun signalHex(dbm: Float): String {
    val t = (dbm.coerceIn(-95f, -45f) + 95f) / 50f
    val weak = intArrayOf(0xE5, 0x39, 0x35)
    val midc = intArrayOf(0xFF, 0xB3, 0x00)
    val strong = intArrayOf(0x43, 0xA0, 0x47)
    val (a, b, u) = if (t < 0.5f) Triple(weak, midc, t * 2f) else Triple(midc, strong, (t - 0.5f) * 2f)
    return "#" + (0..2).joinToString("") { mix(a[it], b[it], u).toString(16).padStart(2, '0') }
}

fun coverageHex(level: Int): String =
    when (level) {
        2 -> "#43A047"
        1 -> "#FFB300"
        else -> "#E53935"
    }

private fun esc(s: String) =
    s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

/**
 * Vector export of the survey: floor plan, interpolated heatmap (signal or coverage view), measurement points
 * with their dBm, scale bar and legend. Opens in any browser, Inkscape, Illustrator, Word or Figma.
 */
@OptIn(ExperimentalEncodingApi::class)
fun heatmapSvg(
    pts: List<HeatmapPoint>,
    grid: HeatGrid,
    bounds: Bounds,
    plan: FloorPlan?,
    title: String,
    coverage: Boolean,
    thresholdDbm: Int,
    opacity: Float,
    radius: Float,
    stats: HeatStats,
): String {
    val w = 1200f
    val k = w / bounds.width
    val h = bounds.height * k
    val extra = 70f

    fun sx(x: Float) = (x - bounds.minX) * k

    fun sy(y: Float) = (bounds.maxY - y) * k
    return buildString {
        appendLine(
            """<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="0 0 ${w.toInt()} ${(h + extra).toInt()}" width="${w.toInt()}" height="${(h + extra).toInt()}" font-family="sans-serif">""",
        )
        appendLine("""<rect width="100%" height="100%" fill="#ffffff"/>""")
        if (plan != null) {
            val mime = if (plan.name.lowercase().let { it.endsWith(".jpg") || it.endsWith(".jpeg") }) "jpeg" else "png"
            appendLine(
                """<image x="0" y="0" width="${w.toInt()}" height="${h.toInt()}" preserveAspectRatio="none" xlink:href="data:image/$mime;base64,${Base64.encode(
                    plan.bytes,
                )}"/>""",
            )
        } else {
            appendLine("""<rect width="${w.toInt()}" height="${h.toInt()}" fill="#f4f4f4"/>""")
        }
        val cw = w / grid.cols
        val ch = h / grid.rows
        appendLine("""<g shape-rendering="crispEdges">""")
        for (r in 0 until grid.rows) {
            for (c in 0 until grid.cols) {
                val i = r * grid.cols + c
                val dbm = grid.dbm[i]
                if (dbm.isNaN()) continue
                val fade = (1f - grid.nearest[i] / radius).coerceIn(0.1f, 1f)
                val fill = if (coverage) coverageHex(coverageLevel(dbm, thresholdDbm)) else signalHex(dbm)
                appendLine(
                    """<rect x="${fixed(
                        c * cw,
                        1,
                    )}" y="${fixed(r * ch, 1)}" width="${fixed(cw + 0.6f, 1)}" height="${fixed(
                        ch + 0.6f,
                        1,
                    )}" fill="$fill" fill-opacity="${fixed(opacity * fade, 2)}"/>""",
                )
            }
        }
        appendLine("</g>")
        pts.forEach { p ->
            appendLine(
                """<circle cx="${fixed(
                    sx(p.x),
                    1,
                )}" cy="${fixed(
                    sy(p.y),
                    1,
                )}" r="7" fill="${signalHex(p.rssi.toFloat())}" stroke="#fff" stroke-width="2"/>""",
            )
            appendLine(
                """<text x="${fixed(
                    sx(p.x) + 10,
                    1,
                )}" y="${fixed(
                    sy(p.y) - 8,
                    1,
                )}" font-size="11" fill="#222" stroke="#fff" stroke-width="0.4">${p.rssi}</text>""",
            )
        }
        val step = listOf(1f, 2f, 5f, 10f, 20f, 50f, 100f).firstOrNull { it * k >= 90f } ?: 100f
        val by = h + 30f
        appendLine("""<line x1="20" y1="$by" x2="${20 + step * k}" y2="$by" stroke="#222" stroke-width="3"/>""")
        appendLine("""<text x="20" y="${by - 6}" font-size="12" fill="#222">${step.toInt()} m</text>""")
        appendLine(
            """<text x="${w / 2}" y="${by - 6}" font-size="14" font-weight="bold" fill="#222" text-anchor="middle">${esc(
                title,
            )}</text>""",
        )
        appendLine(
            """<text x="${w / 2}" y="${by + 14}" font-size="12" fill="#444" text-anchor="middle">${stats.count} pts - avg ${stats.avg} dBm - min ${stats.min} - max ${stats.max} - ${stats.coveragePct}% >= $thresholdDbm dBm</text>""",
        )
        // legend
        val lx = w - 260f
        appendLine(
            """<defs><linearGradient id="g">${listOf(-95f, -70f, -45f).mapIndexed {
                i,
                d,
                ->
                """<stop offset="${i * 50}%" stop-color="${signalHex(d)}"/>"""
            }.joinToString("")}</linearGradient></defs>""",
        )
        appendLine("""<rect x="$lx" y="${by - 8}" width="240" height="10" rx="5" fill="url(#g)"/>""")
        appendLine(
            """<text x="$lx" y="${by + 18}" font-size="11" fill="#222">-95 dBm</text><text x="${lx + 240}" y="${by + 18}" font-size="11" fill="#222" text-anchor="end">-45 dBm</text>""",
        )
        appendLine("</svg>")
    }
}
