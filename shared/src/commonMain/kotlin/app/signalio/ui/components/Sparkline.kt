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

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke

/** Minimal line chart of dBm samples (null = not seen). */
@Composable
fun Sparkline(
    values: List<Int?>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val span = (values.size - 1).coerceAtLeast(1)

        fun y(v: Int) = size.height - ((v.coerceIn(-100, -30) + 100) / 70f) * size.height
        var seg = mutableListOf<Offset>()
        val segments = mutableListOf(seg)
        values.forEachIndexed { i, v ->
            if (v == null) {
                if (seg.isNotEmpty()) {
                    seg = mutableListOf()
                    segments += seg
                }
            } else {
                seg.add(Offset(i.toFloat() / span * size.width, y(v)))
            }
        }
        segments.filter { it.size >= 2 }.forEach { pts ->
            val line =
                Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    for (i in 1 until pts.size) {
                        val a = pts[i - 1]
                        val b = pts[i]
                        val mx = (a.x + b.x) / 2f
                        cubicTo(mx, a.y, mx, b.y, b.x, b.y)
                    }
                }
            val fill =
                Path().apply {
                    addPath(line)
                    lineTo(pts.last().x, size.height)
                    lineTo(pts.first().x, size.height)
                    close()
                }
            drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.3f), color.copy(alpha = 0f))))
            drawPath(line, color, style = Stroke(width = 5f, cap = StrokeCap.Round))
        }
    }
}
