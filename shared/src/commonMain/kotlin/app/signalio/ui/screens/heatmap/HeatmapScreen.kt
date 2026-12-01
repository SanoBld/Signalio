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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.signalio.core.util.fixed
import app.signalio.data.heatmap.Bounds
import app.signalio.data.heatmap.DEFAULT_COVERAGE_DBM
import app.signalio.data.heatmap.FloorPlan
import app.signalio.data.heatmap.HeatmapEngine
import app.signalio.data.heatmap.HeatmapState
import app.signalio.data.heatmap.coverageLevel
import app.signalio.data.heatmap.gridFor
import app.signalio.data.heatmap.heatBounds
import app.signalio.data.heatmap.heatStats
import app.signalio.data.heatmap.heatmapSvg
import app.signalio.data.heatmap.trustRadius
import app.signalio.data.heatmap.valuePoints
import app.signalio.data.location.GeoFix
import app.signalio.data.map.MapStyle
import app.signalio.data.map.TileCache
import app.signalio.data.map.mapAttribution
import app.signalio.data.map.tileUrl
import app.signalio.data.prefs.AppSettings
import app.signalio.data.repository.ScanRepository
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_delete
import app.signalio.shared.res.ic_download
import app.signalio.shared.res.ic_map
import app.signalio.shared.res.ic_pause
import app.signalio.shared.res.ic_play_arrow
import app.signalio.shared.res.ic_share
import app.signalio.shared.res.ic_upload
import app.signalio.ui.components.ExpressiveButton
import app.signalio.ui.components.ExpressiveButtonGroup
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.ExpressiveChip
import app.signalio.ui.components.ExpressiveOutlinedButton
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.ExpressiveTonalButton
import app.signalio.ui.components.SIcon
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalIsWide
import app.signalio.ui.theme.LocalReduceMotion
import app.signalio.ui.theme.signalColor
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.koin.compose.koinInject
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

/** Maps metres <-> screen pixels, including the user's zoom and pan. */
private class Mapper(
    val b: Bounds,
    val w: Float,
    val h: Float,
    val zoom: Float = 1f,
    val pan: Offset = Offset.Zero,
) {
    private val base = min(w / b.width, h / b.height)
    val scale = base * zoom
    private val bx = (w - b.width * base) / 2f
    private val by = (h - b.height * base) / 2f

    private fun sx(baseX: Float) = w / 2f + (baseX - w / 2f) * zoom + pan.x

    private fun sy(baseY: Float) = h / 2f + (baseY - h / 2f) * zoom + pan.y

    fun px(x: Float) = sx(bx + (x - b.minX) * base)

    fun py(y: Float) = sy(by + (b.maxY - y) * base)

    fun mx(px: Float) = b.minX + ((w / 2f + (px - pan.x - w / 2f) / zoom) - bx) / base

    fun my(py: Float) = b.maxY - ((h / 2f + (py - pan.y - h / 2f) / zoom) - by) / base
}

private enum class HeatView { SIGNAL, COVERAGE }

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
    val plan by state.plan.collectAsState()
    val apNames by state.apNames.collectAsState()
    val mapStyle by settings.mapStyle.state.collectAsState()
    val snap by repo.latest.collectAsState()
    val nets = snap.networks.sortedByDescending { it.rssi }.take(16)
    val active = target ?: nets.firstOrNull()?.bssid
    val activeName =
        (
            apNames[active] ?: nets
                .firstOrNull {
                    it.bssid == active
                }?.ssid
        ).orEmpty().ifBlank { active.orEmpty() }
    val measurer = rememberTextMeasurer()
    val cs = MaterialTheme.colorScheme
    val t = LocalStrings.current
    val wide = LocalIsWide.current
    val share =
        app.signalio.core.share
            .rememberShareActions()

    var view by remember { mutableStateOf(HeatView.SIGNAL) }
    var threshold by remember { mutableStateOf(DEFAULT_COVERAGE_DBM) }
    var opacity by remember { mutableFloatStateOf(0.75f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var widthDialog by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Capped at 4096 px: a large scanned plan would otherwise take ~100 MB once decoded.
    val planImage =
        remember(plan?.bytes) {
            plan?.bytes?.let { b ->
                runCatching { b.decodeToImageBitmap().cappedTo(MAX_PLAN_SIDE) }.getOrNull()
            }
        }
    val bounds = heatBounds(points, pos, plan)
    val boundsNow by rememberUpdatedState(bounds)
    val zoomNow by rememberUpdatedState(zoom)
    val panNow by rememberUpdatedState(pan)
    val planNow by rememberUpdatedState(plan)

    val shown = remember(points, active) { valuePoints(points, active) }
    val radius = trustRadius(bounds)
    val grid =
        remember(shown, bounds.minX, bounds.minY, bounds.maxX, bounds.maxY) {
            if (shown.isEmpty()) null else gridFor(engine, shown, bounds)
        }
    val stats = remember(shown, grid, threshold) { heatStats(shown, grid, threshold, radius) }

    val pulse: Float =
        if (LocalReduceMotion.current ||
            pos == null
        ) {
            0f
        } else {
            rememberInfiniteTransition(label = "pulse")
                .animateFloat(
                    0f,
                    1f,
                    infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
                    label = "p",
                ).value
        }
    val gpsOn = plan == null && state.location.isSupported && state.location.isAvailable()
    val status =
        when {
            plan != null -> t.hmTapToMeasure
            !state.location.isSupported -> t.hmNoGps
            !gpsOn -> t.hmGpsOff
            pos == null -> t.hmWaiting
            else -> t.hmReady(acc?.toInt() ?: 0)
        }

    fun applyZoom(
        centroid: Offset,
        factor: Float,
        panChange: Offset,
        size: androidx.compose.ui.unit.IntSize,
    ) {
        val nz = (zoomNow * factor).coerceIn(1f, 12f)
        val c0 = Offset(size.width / 2f, size.height / 2f)
        val k = nz / zoomNow
        pan = if (nz <= 1.001f) Offset.Zero else (centroid - c0) - ((centroid - c0) - panNow) * k + panChange
        zoom = nz
    }

    fun loadPlan(
        name: String,
        bytes: ByteArray,
    ) {
        val img = runCatching { bytes.decodeToImageBitmap() }.getOrNull()
        if (img == null || img.width <= 0) {
            error = t.hmPlanInvalid
            return
        }
        zoom = 1f
        pan = Offset.Zero
        state.setPlan(FloorPlan(name, bytes, img.height.toFloat() / img.width, 20f))
        widthDialog = true
    }

    fun summary(): String =
        buildString {
            appendLine("Signalio - Heatmap")
            if (plan !=
                null
            ) {
                appendLine(
                    "${t.hmPlan}: ${plan?.name} (${fixed(plan?.widthM ?: 0f, 1)} m x ${fixed(
                        plan?.heightM ?: 0f,
                        1,
                    )} m)",
                )
            }
            appendLine("${t.hmAps}: $activeName [$active]")
            appendLine(t.measurements(points.size))
            appendLine(
                "${t.hmMetricAvg}: ${stats.avg} dBm | ${t.hmMetricMin}: ${stats.min} dBm | ${t.hmMetricMax}: ${stats.max} dBm",
            )
            appendLine("${t.hmMetricCov} (>= $threshold dBm): ${stats.coveragePct}%")
        }

    fun saveSvg() {
        val g = grid ?: return
        val title =
            "$activeName - " +
                if (view == HeatView.COVERAGE) "${t.hmViewCoverage} >= $threshold dBm" else t.hmViewSignal
        share.saveFile(
            "signalio-heatmap.svg",
            "image/svg+xml",
            heatmapSvg(shown, g, bounds, plan, title, view == HeatView.COVERAGE, threshold, opacity, radius, stats),
        )
    }

    val header: @Composable () -> Unit = {
        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                status,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            app.signalio.ui.components.ShareMenuButton(
                listOfNotNull(
                    app.signalio.ui.components.MenuAction(t.hmOpenProject, Res.drawable.ic_upload) {
                        share.pickFile { txt ->
                            if (txt != null &&
                                !state.importProject(txt)
                            ) {
                                error = t.hmProjectInvalid
                            }
                        }
                    },
                ) +
                    if (points.isEmpty()) {
                        emptyList()
                    } else {
                        listOf(
                            app.signalio.ui.components
                                .MenuAction(t.hmExportSvg, Res.drawable.ic_download) { saveSvg() },
                            app.signalio.ui.components.MenuAction(t.hmExportCsvAll, Res.drawable.ic_download) {
                                share.saveFile(
                                    "signalio-heatmap.csv",
                                    "text/csv",
                                    app.signalio.core.export
                                        .heatmapCsv(points, apNames),
                                )
                            },
                            app.signalio.ui.components.MenuAction(t.hmExportProject, Res.drawable.ic_download) {
                                share.saveFile("signalio-heatmap.json", "application/json", state.exportProject())
                            },
                            app.signalio.ui.components.MenuAction(t.hmShareSummary, Res.drawable.ic_share) {
                                share.shareText("Signalio", summary())
                            },
                        )
                    },
            )
        }
    }

    val planBar: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ExpressiveTonalButton({
                    share.pickImage { r ->
                        if (r !=
                            null
                        ) {
                            loadPlan(r.first, r.second)
                        }
                    }
                }, Modifier.weight(1f)) {
                    SIcon(Res.drawable.ic_map, size = 18.dp)
                    Text("  " + if (plan == null) t.hmPlan else t.hmChangePlan)
                }
                if (plan != null) {
                    ExpressiveOutlinedButton({ widthDialog = true }) { Text("${fixed(plan?.widthM ?: 0f, 0)} m") }
                    ExpressiveOutlinedButton({
                        state.setPlan(null)
                        zoom = 1f
                        pan = Offset.Zero
                    }) { SIcon(Res.drawable.ic_delete, size = 18.dp) }
                }
            }
            ExpressiveButtonGroup(
                HeatView.entries,
                view,
                { view = it },
                { if (it == HeatView.SIGNAL) t.hmViewSignal else t.hmViewCoverage },
            )
            if (view == HeatView.COVERAGE) {
                Text(t.hmThreshold, style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        listOf(-55, -60, -67, -70, -75, -80),
                    ) { v -> ExpressiveChip(v == threshold, { threshold = v }, "$v dBm") }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    t.hmOpacity,
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant,
                    modifier = Modifier.width(80.dp),
                )
                Slider(opacity, { opacity = it }, valueRange = 0.2f..1f, modifier = Modifier.weight(1f))
            }
        }
    }

    val apChips: @Composable () -> Unit = {
        if (nets.isEmpty()) {
            Text(t.hmNoReadings, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        } else {
            Text(t.hmAps, style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(nets, key = { it.bssid }) { n ->
                    ExpressiveChip(n.bssid == active, { state.select(n.bssid) }, n.ssid.ifBlank { n.bssid })
                }
            }
        }
    }

    val statsCard: @Composable () -> Unit = {
        ExpressiveCard(colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(
                    t.hmMetricAvg to "${stats.avg}",
                    t.hmMetricMin to "${stats.min}",
                    t.hmMetricMax to "${stats.max}",
                    t.hmMetricCov to "${stats.coveragePct}%",
                ).forEach { (label, v) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (stats.count ==
                                0
                            ) {
                                "-"
                            } else {
                                v
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.primary,
                        )
                        Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }

    val legend: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Canvas(Modifier.fillMaxWidth().height(10.dp)) {
                val brush =
                    if (view == HeatView.SIGNAL) {
                        Brush.horizontalGradient(listOf(signalColor(-95f), signalColor(-70f), signalColor(-45f)))
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFE53935),
                                Color(0xFFE53935),
                                Color(0xFFFFB300),
                                Color(0xFF43A047),
                                Color(0xFF43A047),
                            ),
                        )
                    }
                drawRoundRect(brush, size = size, cornerRadius = CornerRadius(20f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("-95 dBm", style = MaterialTheme.typography.labelSmall)
                Text(t.measurements(points.size), style = MaterialTheme.typography.labelLarge)
                Text("-45 dBm", style = MaterialTheme.typography.labelSmall)
            }
        }
    }

    val actions: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (gpsOn) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExpressiveButton({ state.toggleRecording() }, Modifier.weight(1f)) {
                        SIcon(if (recording) Res.drawable.ic_pause else Res.drawable.ic_play_arrow, size = 20.dp)
                        Text("  " + if (recording) t.pause else t.record)
                    }
                    ExpressiveTonalButton(
                        { state.markHere() },
                        Modifier.weight(1f),
                        enabled = pos != null,
                    ) { Text(t.markHere) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpressiveOutlinedButton(
                    { state.undo() },
                    Modifier.weight(1f),
                    enabled = points.isNotEmpty(),
                ) { Text(t.undo) }
                ExpressiveOutlinedButton({
                    zoom = 1f
                    pan = Offset.Zero
                }, Modifier.weight(1f), enabled = zoom != 1f) { Text(t.hmZoomReset) }
                ExpressiveOutlinedButton(
                    { state.clear() },
                    Modifier.weight(1f),
                    enabled =
                        points.isNotEmpty() || pos != null,
                ) { Text(t.resetAction) }
            }
        }
    }

    val canvas: @Composable (Modifier) -> Unit = { mod ->
        Canvas(
            mod
                .clip(RoundedCornerShape(28.dp))
                .pointerInput(Unit) {
                    detectTransformGestures {
                        centroid,
                        panChange,
                        zoomChange,
                        _,
                        ->
                        applyZoom(centroid, zoomChange, panChange, size)
                    }
                }.pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val e = awaitPointerEvent()
                            if (e.type == PointerEventType.Scroll) {
                                val c = e.changes.first()
                                applyZoom(
                                    c.position,
                                    if (c.scrollDelta.y <
                                        0f
                                    ) {
                                        1.15f
                                    } else {
                                        1f / 1.15f
                                    },
                                    Offset.Zero,
                                    size,
                                )
                                e.changes.forEach { it.consume() }
                            }
                        }
                    }
                }.pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { p ->
                            val m = Mapper(boundsNow, size.width.toFloat(), size.height.toFloat(), zoomNow, panNow)
                            val x = m.mx(p.x)
                            val y = m.my(p.y)
                            val pl = planNow
                            if (pl == null || (x in 0f..pl.widthM && y in 0f..pl.heightM)) state.addAt(x, y)
                        },
                        onLongPress = { p ->
                            val m = Mapper(boundsNow, size.width.toFloat(), size.height.toFloat(), zoomNow, panNow)
                            state.removeNear(m.mx(p.x), m.my(p.y), 28f / m.scale)
                        },
                    )
                },
        ) {
            val m = Mapper(bounds, size.width, size.height, zoom, pan)
            drawRoundRect(cs.surfaceContainerLow, size = size, cornerRadius = CornerRadius(28f))
            val mapOrigin = origin
            val mapOn = plan == null && mapStyle != MapStyle.OFF && mapOrigin != null
            clipRect {
                if (mapOn && mapOrigin != null) drawMap(mapStyle, tiles, mapOrigin, m)
                planImage?.let { img ->
                    val left = m.px(0f)
                    val top = m.py(bounds.maxY)
                    drawImage(
                        img,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(img.width, img.height),
                        dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                        dstSize =
                            IntSize(
                                (bounds.width * m.scale).roundToInt(),
                                (bounds.height * m.scale).roundToInt(),
                            ),
                    )
                }
                // metric grid
                val steps = listOf(1f, 2f, 5f, 10f, 20f, 50f, 100f)
                val step = steps.firstOrNull { it * m.scale >= 48f } ?: 100f
                if (planImage == null) {
                    var gx = floor(bounds.minX / step) * step
                    while (gx <= bounds.maxX) {
                        drawLine(
                            cs.outlineVariant.copy(alpha = 0.35f),
                            Offset(m.px(gx), m.py(bounds.minY)),
                            Offset(m.px(gx), m.py(bounds.maxY)),
                        )
                        gx += step
                    }
                    var gy = floor(bounds.minY / step) * step
                    while (gy <= bounds.maxY) {
                        drawLine(
                            cs.outlineVariant.copy(alpha = 0.35f),
                            Offset(m.px(bounds.minX), m.py(gy)),
                            Offset(m.px(bounds.maxX), m.py(gy)),
                        )
                        gy += step
                    }
                }
                // heat
                grid?.let { g ->
                    val cw = bounds.width * m.scale / g.cols
                    val ch = bounds.height * m.scale / g.rows
                    val x0 = m.px(bounds.minX)
                    val y0 = m.py(bounds.maxY)
                    val base = if (mapOn || planImage != null) opacity * 0.8f else opacity
                    for (r in 0 until g.rows) {
                        for (c in 0 until g.cols) {
                            val i = r * g.cols + c
                            val dbm = g.dbm[i]
                            if (dbm.isNaN()) continue
                            val fade = (1f - g.nearest[i] / radius).coerceIn(0.1f, 1f)
                            val color =
                                if (view == HeatView.COVERAGE) {
                                    when (coverageLevel(dbm, threshold)) {
                                        2 -> Color(0xFF43A047)
                                        1 -> Color(0xFFFFB300)
                                        else -> Color(0xFFE53935)
                                    }
                                } else {
                                    signalColor(dbm)
                                }
                            drawRect(
                                color.copy(alpha = base * fade),
                                Offset(x0 + c * cw, y0 + r * ch),
                                Size(
                                    cw + 1f,
                                    ch + 1f,
                                ),
                            )
                        }
                    }
                }
                // samples
                shown.forEach { p ->
                    val o = Offset(m.px(p.x), m.py(p.y))
                    drawCircle(Color.White, 12f, o)
                    drawCircle(signalColor(p.rssi.toFloat()), 8f, o)
                    if (m.scale > 14f) {
                        drawText(
                            measurer,
                            "${p.rssi}",
                            o + Offset(12f, -22f),
                            TextStyle(fontSize = 10.sp, color = cs.onSurface),
                        )
                    }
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
            if (mapOn) {
                val at = measurer.measure(mapAttribution(mapStyle), TextStyle(fontSize = 9.sp, color = Color.Black))
                val aw = at.size.width.toFloat()
                val ah = at.size.height.toFloat()
                drawRect(
                    Color.White.copy(alpha = 0.75f),
                    Offset(size.width - aw - 14f, size.height - ah - 10f),
                    Size(
                        aw + 8f,
                        ah + 4f,
                    ),
                )
                drawText(at, topLeft = Offset(size.width - aw - 10f, size.height - ah - 8f))
            }
            // scale bar (always on top, follows zoom)
            val sstep = listOf(1f, 2f, 5f, 10f, 20f, 50f, 100f).firstOrNull { it * m.scale >= 48f } ?: 100f
            drawLine(
                cs.onSurfaceVariant,
                Offset(20f, size.height - 22f),
                Offset(
                    20f + sstep * m.scale,
                    size.height - 22f,
                ),
                strokeWidth = 4f,
            )
            drawText(
                measurer,
                "${sstep.toInt()} m",
                Offset(20f, size.height - 22f - 16f),
                TextStyle(fontSize = 10.sp, color = cs.onSurfaceVariant),
            )
        }
    }

    if (widthDialog && plan != null) {
        var w by remember(plan) { mutableFloatStateOf(plan?.widthM ?: 20f) }
        AlertDialog(
            onDismissRequest = { widthDialog = false },
            title = { Text(t.hmPlanWidth) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(t.hmPlanWidthDesc, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    Text("${fixed(w, 1)} m", style = MaterialTheme.typography.headlineSmall, color = cs.primary)
                    Slider(w, { w = (it * 2f).roundToInt() / 2f }, valueRange = 3f..200f)
                }
            },
            confirmButton = {
                ExpressiveTextButton({
                    state.setPlanWidth(w)
                    widthDialog = false
                }) { Text(t.done) }
            },
            dismissButton = { ExpressiveTextButton({ widthDialog = false }) { Text(t.cancel) } },
        )
    }
    error?.let { msg ->
        AlertDialog(
            onDismissRequest = { error = null },
            text = { Text(msg) },
            confirmButton = { ExpressiveTextButton({ error = null }) { Text(t.close) } },
        )
    }

    val mapStyleBar: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (state.location.isSupported && plan == null) {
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
                if (mapStyle != MapStyle.OFF &&
                    origin == null
                ) {
                    Text(t.mapWaitingFix, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
            }
        }
    }

    if (wide) {
        Row(modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(
                Modifier.width(340.dp).verticalScroll(rememberScrollState()).padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                header()
                mapStyleBar()
                planBar()
                apChips()
                statsCard()
                legend()
                actions()
                Text(t.hmHint, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            canvas(Modifier.weight(1f).fillMaxHeight().padding(bottom = 12.dp))
        }
    } else {
        Column(
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            header()
            mapStyleBar()
            apChips()
            canvas(Modifier.fillMaxWidth().height(420.dp))
            legend()
            statsCard()
            planBar()
            Column(Modifier.padding(bottom = 12.dp)) { actions() }
        }
    }
}

private fun tileLat(
    y: Int,
    n: Int,
): Double = atan(sinh(PI * (1.0 - 2.0 * y / n))) * 180.0 / PI

/** Draws slippy-map tiles behind the heatmap, aligned on the local metric plan around [origin]. */
private fun DrawScope.drawMap(
    style: MapStyle,
    cache: TileCache,
    origin: GeoFix,
    m: Mapper,
) {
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

private const val MAX_PLAN_SIDE = 4096

/** Returns this image scaled down so its longest side is at most [maxSide] px (same image if already smaller). */
private fun androidx.compose.ui.graphics.ImageBitmap.cappedTo(maxSide: Int): androidx.compose.ui.graphics.ImageBitmap {
    val longest = max(width, height)
    if (longest <= maxSide) return this
    val f = maxSide.toFloat() / longest
    val w = (width * f).roundToInt().coerceAtLeast(1)
    val h = (height * f).roundToInt().coerceAtLeast(1)
    val out =
        androidx.compose.ui.graphics
            .ImageBitmap(w, h)
    androidx.compose.ui.graphics.Canvas(out).drawImageRect(
        this,
        IntOffset.Zero,
        IntSize(width, height),
        IntOffset.Zero,
        IntSize(w, h),
        androidx.compose.ui.graphics
            .Paint()
            .apply { filterQuality = androidx.compose.ui.graphics.FilterQuality.High },
    )
    return out
}
