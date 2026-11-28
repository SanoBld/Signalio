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
package app.signalio.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Channels
import kotlin.math.abs

private fun range(band: WifiBand): Pair<Float, Float> = when (band) {
    WifiBand.GHZ_2_4 -> 2400f to 2490f
    WifiBand.GHZ_5 -> 5150f to 5850f
    WifiBand.GHZ_6 -> 5925f to 7125f
    WifiBand.UNKNOWN -> 0f to 1f
}

private fun channelFreq(band: WifiBand, ch: Int): Float = when (band) {
    WifiBand.GHZ_2_4 -> 2407f + ch * 5
    WifiBand.GHZ_5 -> 5000f + ch * 5
    WifiBand.GHZ_6 -> 5950f + ch * 5
    WifiBand.UNKNOWN -> 0f
}

@Composable
fun ChannelChart(
    networks: List<WifiNetwork>,
    band: WifiBand,
    modifier: Modifier = Modifier,
    selected: String? = null,
    onSelect: (String?) -> Unit = {},
) {
    val measurer = rememberTextMeasurer()
    val axis = MaterialTheme.colorScheme.onSurfaceVariant
    val grid = MaterialTheme.colorScheme.outlineVariant
    val surface = MaterialTheme.colorScheme.surfaceContainerLow
    val grow = remember(band) { Animatable(0f) }
    LaunchedEffect(band) { grow.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
    val g = grow.value
    Canvas(
        modifier.pointerInput(networks, band) {
            detectTapGestures { pos ->
                val (f0, f1) = range(band)
                val f = f0 + (pos.x - 8f) / (size.width - 16f) * (f1 - f0)
                val hit = networks.filter { abs(it.frequencyMhz - f) <= it.width.mhz / 2f }.maxByOrNull { it.rssi }
                onSelect(hit?.bssid)
            }
        },
    ) {
        val (f0, f1) = range(band)
        val left = 8f
        val bottom = size.height - 28f
        val top = 12f
        fun x(f: Float) = left + (f - f0) / (f1 - f0) * (size.width - 2 * left)
        fun y(dbm: Int) = bottom - ((dbm.coerceIn(-100, -30) + 100) / 70f) * (bottom - top)

        drawRoundRect(surface, topLeft = Offset(0f, 0f), size = size, cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f))
        listOf(-90, -70, -50, -30).forEach { d ->
            drawLine(grid, Offset(left, y(d)), Offset(size.width - left, y(d)), strokeWidth = 1f)
            drawText(measurer, "$d", Offset(left + 4f, y(d) - 14f), TextStyle(fontSize = 9.sp, color = axis))
        }
        val chans = when (band) {
            WifiBand.GHZ_2_4 -> Channels.channels24
            WifiBand.GHZ_5 -> Channels.channels5
            WifiBand.GHZ_6 -> Channels.channels6
            WifiBand.UNKNOWN -> emptyList()
        }
        val step = chans.size / 10 + 1
        chans.forEachIndexed { i, ch ->
            if (i % step == 0) {
                val cx = x(channelFreq(band, ch))
                drawLine(grid.copy(alpha = 0.4f), Offset(cx, top), Offset(cx, bottom), strokeWidth = 1f)
                drawText(measurer, "$ch", Offset(cx - 6f, bottom + 6f), TextStyle(fontSize = 10.sp, color = axis))
            }
        }
        val ordered = networks.sortedBy { if (it.bssid == selected) 1 else 0 }
        ordered.forEach { n ->
            val c = colorFor(n.bssid)
            val dim = selected != null && n.bssid != selected
            val a = if (dim) 0.3f else 1f
            val half = n.width.mhz / 2f
            val fc = n.frequencyMhz.toFloat()
            val x0 = x(fc - half)
            val x1 = x(fc + half)
            val peak = bottom - (bottom - y(n.rssi)) * g
            val ctrl = bottom - (bottom - peak) / 0.75f
            val path = Path().apply {
                moveTo(x0, bottom)
                cubicTo(x0, ctrl, x1, ctrl, x1, bottom)
            }
            drawPath(path, Brush.verticalGradient(listOf(c.copy(alpha = 0.45f * a), c.copy(alpha = 0.03f)), startY = peak, endY = bottom))
            drawPath(path, c.copy(alpha = a), style = Stroke(width = if (n.bssid == selected) 7f else 3f, cap = StrokeCap.Round))
            drawText(
                measurer, n.ssid.ifBlank { "?" }, Offset(x(fc) - 20f, peak - 18f),
                TextStyle(fontSize = 10.sp, color = c.copy(alpha = a), fontWeight = FontWeight.SemiBold),
            )
        }
    }
}
