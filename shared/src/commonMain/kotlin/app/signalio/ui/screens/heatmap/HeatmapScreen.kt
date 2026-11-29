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
package app.signalio.ui.screens.heatmap

import app.signalio.shared.res.ic_download
import app.signalio.ui.theme.LocalReduceMotion
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import app.signalio.data.location.GeoFix
import app.signalio.data.map.MapStyle
import app.signalio.data.map.TileCache
import app.signalio.data.map.mapAttribution
import app.signalio.data.map.tileUrl
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.signalio.core.model.HeatmapPoint
import app.signalio.data.heatmap.Bounds
import app.signalio.data.heatmap.HeatmapEngine
import app.signalio.data.heatmap.HeatmapState
import app.signalio.data.heatmap.LocalPos
import app.signalio.data.repository.ScanRepository
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_pause
import app.signalio.shared.res.ic_play_arrow
import app.signalio.data.prefs.AppSettings
import app.signalio.shared.res.ic_map
import app.signalio.ui.components.ExpressiveButton
import app.signalio.ui.components.ExpressiveButtonGroup
import app.signalio.ui.components.ExpressiveChip
import app.signalio.ui.components.ExpressiveOutlinedButton
import app.signalio.ui.components.ExpressiveTonalButton
import app.signalio.ui.components.SIcon
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.signalColor
import org.koin.compose.koinInject
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private class Mapper(val b: Bounds, w: Float, h: Float) {
    val scale = min(w / b.width, h / b.height)
    private val ox = (w - b.width * scale) / 2f
    private val oy = (h - b.height * scale) / 2f
    fun px(x: Float) = ox + (x - b.minX) * scale
    fun py(y: Float) = oy + (b.maxY - y) * scale
    fun mx(px: Float) = b.minX + (px - ox) / scale
    fun my(py: Float) = b.maxY - (py - oy) / scale
}

private fun boundsOf(points: List<HeatmapPoint>, pos: LocalPos?): Bounds {
    val xs = points.map { it.x } + listOfNotNull(pos?.x)
    val ys = points.map { it.y } + listOfNotNull(pos?.y)
    if (xs.isEmpty()) return Bounds(0f, 0f, 20f, 12f)
    var minX = xs.min() - 3f
    var maxX = xs.max() + 3f
    var minY = ys.min() - 3f
    var maxY = ys.max() + 3f
    if (maxX - minX < 20f) { val c = (minX + maxX) / 2f; minX = c - 10f; maxX = c + 10f }
    if (maxY - minY < 12f) { val c = (minY + maxY) / 2f; minY = c - 6f; maxY = c + 6f }
    return Bounds(minX, minY, maxX, maxY)
}

@Composable
fun HeatmapScreen(
    modifier: Modifier = Modifier,
    state: HeatmapState = koinInject(),
    repo: ScanRepository = koinInject(),
    engine: HeatmapEngine = koinInject(),
    tiles: TileCache = koinInject(),
    settings: AppSettings = koinInject(),
) {
    DisposableEffect(Unit) {
        state.start()
        onDispose { state.stop() }
    }
    val points by state.points.collectAsState()
    val target by state.target.collectAsState()
    val pos by state.position.collectAsState()
    val acc by state.accuracy.collectAsState()
    val recording by state.recording.collectAsState()
    val origin by state.origin.collectAsState()
    val mapStyle by settings.mapStyle.state.collectAsState()
    val snap by repo.latest.collectAsState()
    val nets = snap.networks.sortedByDescending { it.rssi }.take(12)
    val active = target ?: nets.firstOrNull()?.bssid
    val measurer = rememberTextMeasurer()
    val cs = MaterialTheme.colorScheme
    val t = LocalStrings.current
    val bounds = boundsOf(points, pos)
    val boundsNow by rememberUpdatedState(bounds)
    val pulse: Float = if (LocalReduceMotion.current) 0f else rememberInfiniteTransition(label = "pulse").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart), label = "p",
    ).value
    val gpsOn = state.location.isSupported && state.location.isAvailable()
    val status = when {
        !state.location.isSupported -> t.hmNoGps
        !gpsOn -> t.hmGpsOff
        pos == null -> t.hmWaiting
        else -> t.hmReady(acc?.toInt() ?: 0)
    }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val shareHm = app.signalio.core.share.rememberShareActions()
        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
            Text(status, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
            if (points.isNotEmpty()) app.signalio.ui.components.ShareMenuButton(
                listOf(
                    app.signalio.ui.components.MenuAction(t.exportPoints, Res.drawable.ic_download) {
                        val name = nets.firstOrNull { it.bssid == active }?.ssid.orEmpty()
                        shareHm.saveFile("signalio-heatmap.csv", "text/csv", app.signalio.core.export.heatmapCsv(points, name))
                    },
                ),
            )
        }
        if (state.location.isSupported) {
            ExpressiveButtonGroup(
                options = MapStyle.entries,
                selected = mapStyle,
                onSelect = { settings.mapStyle.value = it },
                label = {
                    when (it) {
                        MapStyle.OFF -> t.mapOff
                        MapStyle.PLAN -> t.mapPlan
                        MapStyle.SATELLITE -> t.mapSatellite
                    }
                },
                icon = { if (it == MapStyle.OFF) null else Res.drawable.ic_map },
            )
            if (mapStyle != MapStyle.OFF && origin == null) {
                Text(t.mapWaitingFix, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(nets, key = { it.bssid }) { n ->
                ExpressiveChip(n.bssid == active, { state.select(n.bssid) }, n.ssid.ifBlank { n.bssid })
            }
        }
        Canvas(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(28.dp)).pointerInput(Unit) {
                detectTapGestures { p ->
                    val m = Mapper(boundsNow, size.width.toFloat(), size.height.toFloat())
                    state.addAt(m.mx(p.x), m.my(p.y))
                }
            },
        ) {
            val m = Mapper(bounds, size.width, size.height)
            drawRoundRect(cs.surfaceContainerLow, size = size, cornerRadius = CornerRadius(28f))
            val mapOrigin = origin
            val mapOn = mapStyle != MapStyle.OFF && mapOrigin != null
            if (mapOn && mapOrigin != null) drawMap(mapStyle, tiles, mapOrigin, m)
            // metric grid
            val steps = listOf(1f, 2f, 5f, 10f, 20f, 50f, 100f)
            val step = steps.firstOrNull { it * m.scale >= 48f } ?: 100f
            var gx = floor(bounds.minX / step) * step
            while (gx <= bounds.maxX) {
                drawLine(cs.outlineVariant.copy(alpha = 0.35f), Offset(m.px(gx), m.py(bounds.minY)), Offset(m.px(gx), m.py(bounds.maxY)))
                gx += step
            }
            var gy = floor(bounds.minY / step) * step
            while (gy <= bounds.maxY) {
                drawLine(cs.outlineVariant.copy(alpha = 0.35f), Offset(m.px(bounds.minX), m.py(gy)), Offset(m.px(bounds.maxX), m.py(gy)))
                gy += step
            }
            // heat
            if (points.isNotEmpty()) {
                val cols = 56
                val rows = max(8, (cols * bounds.height / bounds.width).toInt())
                val grid = engine.interpolate(points, bounds, cols, rows)
                val cw = bounds.width * m.scale / cols
                val ch = bounds.height * m.scale / rows
                val x0 = m.px(bounds.minX)
                val y0 = m.py(bounds.maxY)
                val radius = max(4f, step * 2.5f)
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val i = r * cols + c
                        val fade = (1f - grid.nearest[i] / radius).coerceIn(0.1f, 1f)
                        drawRect(signalColor(grid.dbm[i]).copy(alpha = (if (mapOn) 0.6f else 0.8f) * fade), Offset(x0 + c * cw, y0 + r * ch), Size(cw + 1f, ch + 1f))
                    }
                }
            }
            if (mapOn) {
                val at = measurer.measure(mapAttribution(mapStyle), TextStyle(fontSize = 9.sp, color = Color.Black))
                val aw = at.size.width.toFloat()
                val ah = at.size.height.toFloat()
                drawRect(Color.White.copy(alpha = 0.75f), Offset(size.width - aw - 14f, size.height - ah - 10f), Size(aw + 8f, ah + 4f))
                drawText(at, topLeft = Offset(size.width - aw - 10f, size.height - ah - 8f))
            }
            // scale bar
            val barPx = step * m.scale
            drawLine(cs.onSurfaceVariant, Offset(20f, size.height - 22f), Offset(20f + barPx, size.height - 22f), strokeWidth = 4f)
            drawText(
                measurer, "${step.toInt()} m", Offset(20f, size.height - 22f - 16f),
                TextStyle(fontSize = 10.sp, color = cs.onSurfaceVariant),
            )
            // samples
            points.forEach { p ->
                val o = Offset(m.px(p.x), m.py(p.y))
                drawCircle(Color.White, 12f, o)
                drawCircle(signalColor(p.rssi.toFloat()), 8f, o)
            }
            // phone position
            pos?.let { ps ->
                val o = Offset(m.px(ps.x), m.py(ps.y))
                val accPx = ((acc ?: 0f) * m.scale).coerceIn(0f, 120f)
                if (accPx > 8f) drawCircle(cs.primary.copy(alpha = 0.12f), accPx, o)
                drawCircle(cs.primary.copy(alpha = 0.35f * (1f - pulse)), 14f + 30f * pulse, o)
                drawCircle(Color.White, 13f, o)
                drawCircle(cs.primary, 9f, o)
            }
        }
        Canvas(Modifier.fillMaxWidth().height(10.dp)) {
            drawRoundRect(
                Brush.horizontalGradient(listOf(signalColor(-95f), signalColor(-70f), signalColor(-45f))),
                size = size,
                cornerRadius = CornerRadius(20f),
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("-95 dBm", style = MaterialTheme.typography.labelSmall)
            Text(t.measurements(points.size), style = MaterialTheme.typography.labelLarge)
            Text("-45 dBm", style = MaterialTheme.typography.labelSmall)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (gpsOn) {
                ExpressiveButton({ state.toggleRecording() }, Modifier.weight(1f)) {
                    SIcon(if (recording) Res.drawable.ic_pause else Res.drawable.ic_play_arrow, size = 20.dp)
                    Text("  " + if (recording) t.pause else t.record)
                }
                ExpressiveTonalButton({ state.markHere() }, Modifier.weight(1f), enabled = pos != null) { Text(t.markHere) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExpressiveOutlinedButton({ state.undo() }, Modifier.weight(1f), enabled = points.isNotEmpty()) { Text(t.undo) }
            ExpressiveOutlinedButton({ state.clear() }, Modifier.weight(1f), enabled = points.isNotEmpty() || pos != null) { Text(t.resetAction) }
        }
    }
}

private fun tileLat(y: Int, n: Int): Double = atan(sinh(PI * (1.0 - 2.0 * y / n))) * 180.0 / PI

/** Draws slippy-map tiles behind the heatmap, aligned on the local metric plan around [origin]. */
private fun DrawScope.drawMap(style: MapStyle, cache: TileCache, origin: GeoFix, m: Mapper) {
    val latRad = origin.latitude * PI / 180.0
    val mPerLat = 110_540.0
    val mPerLon = 111_320.0 * cos(latRad)
    val z = (ln(156_543.03392 * cos(latRad) * m.scale.toDouble()) / ln(2.0)).roundToInt().coerceIn(3, 19)
    val n = 1 shl z
    fun tx(lon: Double) = kotlin.math.floor((lon + 180.0) / 360.0 * n).toInt()
    fun ty(lat: Double): Int {
        val r = lat * PI / 180.0
        return kotlin.math.floor((1.0 - ln(tan(r) + 1.0 / cos(r)) / PI) / 2.0 * n).toInt()
    }
    val west = origin.longitude + m.mx(0f) / mPerLon
    val east = origin.longitude + m.mx(size.width) / mPerLon
    val north = origin.latitude + m.my(0f) / mPerLat
    val south = origin.latitude + m.my(size.height) / mPerLat
    val x0 = tx(west).coerceIn(0, n - 1)
    val x1 = tx(east).coerceIn(0, n - 1)
    val y0 = ty(north).coerceIn(0, n - 1)
    val y1 = ty(south).coerceIn(0, n - 1)
    if ((x1 - x0 + 1) * (y1 - y0 + 1) > 48) return
    clipRect(0f, 0f, size.width, size.height) {
        for (x in x0..x1) {
            for (y in y0..y1) {
                val img = cache.get(tileUrl(style, z, x, y)) ?: continue
                val lonL = x.toDouble() / n * 360.0 - 180.0
                val lonR = (x + 1).toDouble() / n * 360.0 - 180.0
                val left = m.px(((lonL - origin.longitude) * mPerLon).toFloat())
                val right = m.px(((lonR - origin.longitude) * mPerLon).toFloat())
                val top = m.py(((tileLat(y, n) - origin.latitude) * mPerLat).toFloat())
                val bottom = m.py(((tileLat(y + 1, n) - origin.latitude) * mPerLat).toFloat())
                drawImage(
                    img,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(img.width, img.height),
                    dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                    dstSize = IntSize((right - left).roundToInt() + 1, (bottom - top).roundToInt() + 1),
                )
            }
        }
    }
}
