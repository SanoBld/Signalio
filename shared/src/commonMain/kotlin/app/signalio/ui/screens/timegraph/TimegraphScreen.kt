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
package app.signalio.ui.screens.timegraph

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.signalio.core.export.sessionCsv
import app.signalio.core.share.rememberShareActions
import app.signalio.data.repository.ScanRepository
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_delete
import app.signalio.shared.res.ic_download
import app.signalio.shared.res.ic_share
import app.signalio.ui.components.ExpressiveChip
import app.signalio.ui.components.MenuAction
import app.signalio.ui.components.ShareMenuButton
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalReduceMotion
import app.signalio.ui.theme.forKey
import app.signalio.ui.theme.rememberSeriesPalette
import org.koin.compose.koinInject

private fun smooth(pts: List<Offset>): Path =
    Path().apply {
        if (pts.isEmpty()) return@apply
        moveTo(pts[0].x, pts[0].y)
        for (i in 1 until pts.size) {
            val a = pts[i - 1]
            val b = pts[i]
            val mx = (a.x + b.x) / 2f
            cubicTo(mx, a.y, mx, b.y, b.x, b.y)
        }
    }

@Composable
fun TimegraphScreen(
    modifier: Modifier = Modifier,
    repo: ScanRepository = koinInject(),
) {
    val history by repo.history.collectAsState()
    val latest =
        history
            .lastOrNull()
            ?.networks
            .orEmpty()
            .sortedByDescending { it.rssi }
            .take(6)
    var hidden by remember { mutableStateOf(setOf<String>()) }
    val measurer = rememberTextMeasurer()
    val palette = rememberSeriesPalette()
    val grid = MaterialTheme.colorScheme.outlineVariant
    val axis = MaterialTheme.colorScheme.onSurfaceVariant
    val surface = MaterialTheme.colorScheme.surfaceContainerLow
    val reduce = LocalReduceMotion.current
    val reveal = remember(reduce) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(reduce) { if (!reduce) reveal.animateTo(1f, tween(900)) }
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SessionBar(repo)
        Canvas(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 220.dp)
                .padding(horizontal = 16.dp),
        ) {
            val left = 48.dp.toPx()
            val top = 14.dp.toPx()
            val bottom = size.height - 28.dp.toPx()

            fun y(dbm: Int) = bottom - ((dbm.coerceIn(-100, -30) + 100) / 70f) * (bottom - top)
            drawRoundRect(surface, size = size, cornerRadius = CornerRadius(28.dp.toPx()))
            val labelStyle = TextStyle(fontSize = 11.sp, color = axis)
            listOf(-90, -80, -70, -60, -50, -40, -30).forEach { d ->
                drawLine(
                    grid.copy(alpha = 0.7f),
                    Offset(left, y(d)),
                    Offset(size.width - 10f, y(d)),
                    strokeWidth = 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
                )
                drawText(measurer, "$d", Offset(8.dp.toPx(), y(d) - 8.dp.toPx()), labelStyle)
            }
            val span = (history.size - 1).coerceAtLeast(1)
            val secs =
                if (history.size >
                    1
                ) {
                    ((history.last().timestampMs - history.first().timestampMs) / 1000L).toInt()
                } else {
                    0
                }

            fun timeLabel(frac: Float): String = "-${(secs * (1f - frac)).toInt()}s"
            listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { f ->
                val txt = if (f == 1f) "0s" else timeLabel(f)
                val w = measurer.measure(txt, labelStyle).size.width
                val x =
                    (left + f * (size.width - left - 10f) - w / 2f).coerceIn(
                        left - w / 2f,
                        maxOf(
                            left - w / 2f,
                            size.width - w.toFloat(),
                        ),
                    )
                drawText(measurer, txt, Offset(x, bottom + 6.dp.toPx()), labelStyle)
            }
            clipRect(0f, 0f, size.width * reveal.value, size.height) {
                latest.filter { it.bssid !in hidden }.forEach { n ->
                    val c = palette.forKey(n.bssid)
                    val segments = mutableListOf<MutableList<Offset>>()
                    var cur: MutableList<Offset>? = null
                    history.forEachIndexed { i, snap ->
                        val p = snap.networks.firstOrNull { it.bssid == n.bssid }
                        if (p == null) {
                            cur = null
                        } else {
                            val o = Offset(left + i.toFloat() / span * (size.width - left - 10f), y(p.rssi))
                            if (cur == null) cur = mutableListOf<Offset>().also { segments += it }
                            cur!!.add(o)
                        }
                    }
                    segments.forEach { seg ->
                        val line = smooth(seg)
                        val fill =
                            smooth(seg).apply {
                                lineTo(seg.last().x, bottom)
                                lineTo(seg.first().x, bottom)
                                close()
                            }
                        drawPath(
                            fill,
                            Brush.verticalGradient(
                                listOf(c.copy(alpha = 0.22f), c.copy(alpha = 0f)),
                                startY = top,
                                endY = bottom,
                            ),
                        )
                        drawPath(line, c, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawCircle(c, 8f, seg.last())
                    }
                }
            }
        }
        LazyRow(
            Modifier.padding(bottom = 12.dp),
            contentPadding =
                androidx.compose.foundation.layout
                    .PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(latest, key = { it.bssid }) { n ->
                ExpressiveChip(
                    selected = n.bssid !in hidden,
                    onClick = { hidden = if (n.bssid in hidden) hidden - n.bssid else hidden + n.bssid },
                    label = "${n.ssid.ifBlank { "?" }}  ${n.rssi} dBm",
                    leading = { Box(Modifier.size(10.dp).background(palette.forKey(n.bssid), CircleShape)) },
                )
            }
        }
    }
}

/** Record scans into a session, then export or clear it. */
@Composable
private fun SessionBar(repo: ScanRepository) {
    val t = LocalStrings.current
    val share = rememberShareActions()
    val rec by repo.recording.collectAsState()
    val session by repo.session.collectAsState()
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ExpressiveChip(rec, { repo.toggleRecording() }, if (rec) t.sessionStop else t.sessionRecord)
        Text(
            "${session.size} ${t.sessionScans}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (session.isNotEmpty()) {
            ShareMenuButton(
                listOf(
                    MenuAction(
                        t.shareCsv,
                        Res.drawable.ic_share,
                    ) { share.shareText("Signalio session", sessionCsv(session)) },
                    MenuAction(t.saveCsv, Res.drawable.ic_download) {
                        share.saveFile("signalio-session.csv", "text/csv", sessionCsv(session))
                    },
                    MenuAction(t.sessionClear, Res.drawable.ic_delete) { repo.clearSession() },
                ),
            )
        }
    }
}
