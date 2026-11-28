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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.signalio.data.heatmap.HeatmapEngine
import app.signalio.data.heatmap.HeatmapState
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.theme.signalColor
import org.koin.compose.koinInject

@Composable
fun HeatmapScreen(
    modifier: Modifier = Modifier,
    state: HeatmapState = koinInject(),
    repo: ScanRepository = koinInject(),
    engine: HeatmapEngine = koinInject(),
) {
    val points by state.points.collectAsState()
    val target by state.target.collectAsState()
    val snap by repo.latest.collectAsState()
    val nets = snap.networks.sortedByDescending { it.rssi }.take(12)
    val active = target ?: nets.firstOrNull()?.bssid
    val measurer = rememberTextMeasurer()
    val cs = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Tap the plan where you are standing to record the signal of the selected network.",
            style = MaterialTheme.typography.bodyMedium,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(nets, key = { it.bssid }) { n ->
                FilterChip(n.bssid == active, { state.select(n.bssid) }, { Text(n.ssid.ifBlank { n.bssid }) })
            }
        }
        Canvas(
            Modifier.fillMaxWidth().weight(1f).pointerInput(Unit) {
                detectTapGestures { p -> state.addPoint(p.x / size.width, p.y / size.height) }
            },
        ) {
            drawRoundRect(cs.surfaceContainerLow, size = size, cornerRadius = CornerRadius(28f))
            val step = size.width / 8f
            var gx = step
            while (gx < size.width) {
                drawLine(cs.outlineVariant.copy(alpha = 0.4f), Offset(gx, 0f), Offset(gx, size.height))
                gx += step
            }
            var gy = step
            while (gy < size.height) {
                drawLine(cs.outlineVariant.copy(alpha = 0.4f), Offset(0f, gy), Offset(size.width, gy))
                gy += step
            }
            if (points.isNotEmpty()) {
                val cols = 56
                val rows = (cols * size.height / size.width).toInt().coerceAtLeast(8)
                val grid = engine.interpolate(points, cols, rows)
                val cw = size.width / cols
                val ch = size.height / rows
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val i = r * cols + c
                        val fade = (1f - grid.nearest[i] / 0.7f).coerceIn(0.12f, 1f)
                        drawRect(
                            signalColor(grid.dbm[i]).copy(alpha = 0.78f * fade),
                            Offset(c * cw, r * ch),
                            Size(cw + 1f, ch + 1f),
                        )
                    }
                }
            }
            points.forEach { p ->
                val o = Offset(p.x * size.width, p.y * size.height)
                drawCircle(Color.White, 14f, o)
                drawCircle(signalColor(p.rssi.toFloat()), 10f, o)
                drawText(
                    measurer, "${p.rssi}", Offset(o.x + 16f, o.y - 12f),
                    TextStyle(fontSize = 11.sp, color = cs.onSurface, fontWeight = FontWeight.Bold),
                )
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
            Text("${points.size} points", style = MaterialTheme.typography.labelLarge)
            Text("-45 dBm", style = MaterialTheme.typography.labelSmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
            FilledTonalButton({ state.undo() }, enabled = points.isNotEmpty()) { Text("Undo") }
            OutlinedButton({ state.clear() }, enabled = points.isNotEmpty()) { Text("Clear") }
        }
    }
}
