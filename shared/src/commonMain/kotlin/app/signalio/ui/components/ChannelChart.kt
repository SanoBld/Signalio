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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Channels
import app.signalio.ui.theme.LocalReduceMotion
import app.signalio.ui.theme.forKey
import app.signalio.ui.theme.rememberSeriesPalette
import kotlin.math.abs

private fun range(band: WifiBand): Pair<Float, Float> =
    when (band) {
        WifiBand.GHZ_2_4 -> 2400f to 2490f
        WifiBand.GHZ_5 -> 5150f to 5850f
        WifiBand.GHZ_6 -> 5925f to 7125f
        WifiBand.UNKNOWN -> 0f to 1f
    }

private fun channelFreq(
    band: WifiBand,
    ch: Int,
): Float =
    when (band) {
        WifiBand.GHZ_2_4 -> 2407f + ch * 5
        WifiBand.GHZ_5 -> 5000f + ch * 5
        WifiBand.GHZ_6 -> 5950f + ch * 5
        WifiBand.UNKNOWN -> 0f
    }

private const val LEFT = 44f
private const val RIGHT = 12f

@Composable
fun ChannelChart(
    networks: List<WifiNetwork>,
    band: WifiBand,
    modifier: Modifier = Modifier,
    selected: String? = null,
    onSelect: (String?) -> Unit = {},
    emptyText: String = "",
) {
    val measurer = rememberTextMeasurer()
    val cs = MaterialTheme.colorScheme
    val palette = rememberSeriesPalette()
    val reduce = LocalReduceMotion.current
    val grow = remember(band, reduce) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(band, reduce) {
        if (!reduce) grow.animateTo(1f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow))
    }
    val g = grow.value
    val axisStyle = TextStyle(fontSize = 10.sp, color = cs.onSurfaceVariant)
    Canvas(
        modifier.pointerInput(networks, band) {
            detectTapGestures { pos ->
                val (f0, f1) = range(band)
                val f = f0 + (pos.x - LEFT) / (size.width - LEFT - RIGHT) * (f1 - f0)
                val hit = networks.filter { abs(it.frequencyMhz - f) <= it.width.mhz / 2f }.maxByOrNull { it.rssi }
                onSelect(hit?.bssid)
            }
        },
    ) {
        val (f0, f1) = range(band)
        val bottom = size.height - 32f
        val top = 16f

        fun x(f: Float) = LEFT + (f - f0) / (f1 - f0) * (size.width - LEFT - RIGHT)

        fun y(dbm: Int) = bottom - ((dbm.coerceIn(-100, -30) + 100) / 70f) * (bottom - top)

        drawRoundRect(cs.surfaceContainerLow, size = size, cornerRadius = CornerRadius(28.dp.toPx()))
        listOf(-90, -80, -70, -60, -50, -40, -30).forEach { d ->
            drawLine(
                cs.outlineVariant.copy(alpha = 0.7f),
                Offset(LEFT, y(d)),
                Offset(size.width - RIGHT, y(d)),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
            )
            drawText(measurer, "$d", Offset(10f, y(d) - 13f), axisStyle)
        }
        val chans =
            when (band) {
                WifiBand.GHZ_2_4 -> Channels.channels24
                WifiBand.GHZ_5 -> Channels.channels5
                WifiBand.GHZ_6 -> Channels.channels6
                WifiBand.UNKNOWN -> emptyList()
            }
        val step = chans.size / 9 + 1
        chans.forEachIndexed { i, ch ->
            if (i % step == 0) {
                val cx = x(channelFreq(band, ch))
                drawLine(cs.outlineVariant.copy(alpha = 0.35f), Offset(cx, top), Offset(cx, bottom), strokeWidth = 1f)
                val label = measurer.measure("$ch", axisStyle)
                drawText(label, topLeft = Offset(cx - label.size.width / 2f, bottom + 8f))
            }
        }
        if (networks.isEmpty()) {
            val msg = measurer.measure(emptyText, TextStyle(fontSize = 13.sp, color = cs.onSurfaceVariant))
            drawText(msg, topLeft = Offset((size.width - msg.size.width) / 2f, (top + bottom) / 2f))
            return@Canvas
        }
        val ranked = networks.sortedByDescending { it.rssi }
        val labelled = ranked.take(5).map { it.bssid }.toSet() + setOfNotNull(selected)
        val taken = mutableListOf<Rect>()
        ranked.sortedBy { if (it.bssid == selected) 1 else 0 }.forEach { n ->
            val c = palette.forKey(n.bssid)
            val dim = selected != null && n.bssid != selected
            val a = if (dim) 0.28f else 1f
            val fc = n.frequencyMhz.toFloat()
            val half = n.width.mhz / 2f
            val x0 = x(fc - half)
            val x1 = x(fc + half)
            val peak = bottom - (bottom - y(n.rssi)) * g
            val ctrl = bottom - (bottom - peak) / 0.75f
            val path =
                Path().apply {
                    moveTo(x0, bottom)
                    cubicTo(x0, ctrl, x1, ctrl, x1, bottom)
                }
            drawPath(
                path,
                Brush.verticalGradient(
                    listOf(c.copy(alpha = 0.42f * a), c.copy(alpha = 0.02f)),
                    startY = peak,
                    endY = bottom,
                ),
            )
            drawPath(
                path,
                c.copy(alpha = a),
                style =
                    Stroke(
                        width =
                            if (n.bssid ==
                                selected
                            ) {
                                7f
                            } else {
                                3.5f
                            },
                        cap = StrokeCap.Round,
                    ),
            )
        }
        // labels last, with collision avoidance
        ranked.filter { it.bssid in labelled }.forEach { n ->
            val c = palette.forKey(n.bssid)
            val peak = bottom - (bottom - y(n.rssi)) * g
            val layout =
                measurer.measure(
                    n.ssid.ifBlank { "?" }.take(18),
                    TextStyle(fontSize = 11.sp, color = c, fontWeight = FontWeight.SemiBold),
                )
            val w = layout.size.width.toFloat()
            val h = layout.size.height.toFloat()
            val px = (x(n.frequencyMhz.toFloat()) - w / 2f).coerceIn(LEFT, maxOf(LEFT, size.width - RIGHT - w))
            var py = (peak - h - 6f).coerceAtLeast(top)
            var rect = Rect(Offset(px, py), Size(w, h))
            var tries = 0
            while (taken.any { it.overlaps(rect) } && tries < 4) {
                py += h + 2f
                rect = Rect(Offset(px, py), Size(w, h))
                tries++
            }
            if (tries < 4) {
                taken += rect
                drawText(layout, topLeft = Offset(px, py))
            }
        }
    }
}
