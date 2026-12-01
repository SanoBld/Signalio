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
package app.signalio.ui.screens.latency

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.signalio.data.latency.LatencyGrade
import app.signalio.data.latency.LatencyMonitor
import app.signalio.data.latency.LatencyStats
import app.signalio.data.latency.LatencyTarget
import app.signalio.data.latency.TargetState
import app.signalio.data.latency.latencyGrade
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_pause
import app.signalio.shared.res.ic_play_arrow
import app.signalio.ui.components.ExpressiveButton
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.SIcon
import app.signalio.ui.components.StatTile
import app.signalio.ui.components.StatusBadge
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalIsWide
import app.signalio.ui.theme.signalColor
import org.koin.compose.koinInject
import kotlin.math.roundToInt

/** Continuous ping to the router and to the Internet, side by side, to tell a Wi-Fi problem from an ISP one. */
@Composable
fun LatencyScreen(
    modifier: Modifier = Modifier,
    monitor: LatencyMonitor = koinInject(),
) {
    val t = LocalStrings.current
    val s by monitor.state.collectAsState()
    val wide = LocalIsWide.current
    val gateway = s.targets[LatencyTarget.GATEWAY]
    val internet = s.targets[LatencyTarget.INTERNET]
    val sent = internet?.samples?.size ?: 0

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState(),
            ).padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExpressiveButton({ monitor.toggle() }) {
                SIcon(if (s.running) Res.drawable.ic_pause else Res.drawable.ic_play_arrow, size = 18.dp)
                Spacer(Modifier.width(8.dp))
                Text(if (s.running) t.latStop else t.latStart)
            }
            ExpressiveTextButton({ monitor.clear() }, enabled = sent > 0) { Text(t.latClear) }
            Spacer(Modifier.weight(1f))
            if (sent >
                0
            ) {
                Text(
                    t.latSamples(sent),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(t.latHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        val gwCard: @Composable (Modifier) -> Unit = { m ->
            TargetCard(
                t.latGateway,
                t.latGatewayDesc,
                gateway,
                emptyText =
                    if (s.running &&
                        gateway?.host == null
                    ) {
                        t.latNoGateway
                    } else {
                        null
                    },
                modifier = m,
            )
        }
        val netCard: @Composable (Modifier) -> Unit = { m ->
            TargetCard(
                t.latInternet,
                t.latInternetDesc,
                internet ?: TargetState(LatencyMonitor.INTERNET_HOST),
                emptyText = null,
                modifier = m,
            )
        }
        if (wide) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                gwCard(Modifier.weight(1f))
                netCard(Modifier.weight(1f))
            }
        } else {
            gwCard(Modifier.fillMaxWidth())
            netCard(Modifier.fillMaxWidth())
        }
        if (!s.running && sent == 0) {
            Text(
                t.latIdle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Maps a grade onto the app's signal palette (green, amber, red). */
private fun gradeColor(g: LatencyGrade?): Color? =
    when (g) {
        LatencyGrade.EXCELLENT -> signalColor(-45f)
        LatencyGrade.GOOD -> signalColor(-58f)
        LatencyGrade.FAIR -> signalColor(-72f)
        LatencyGrade.POOR -> signalColor(-95f)
        null -> null
    }

private fun ms(v: Float?): String =
    when {
        v == null -> "–"
        v < 10f -> "${(v * 10).roundToInt() / 10f} ms"
        else -> "${v.roundToInt()} ms"
    }

@Composable
private fun TargetCard(
    title: String,
    desc: String,
    target: TargetState?,
    emptyText: String?,
    modifier: Modifier,
) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val stats: LatencyStats? = target?.stats
    val grade = stats?.let(::latencyGrade)
    val accent = gradeColor(grade) ?: cs.outline
    ExpressiveCard(modifier, colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        listOfNotNull(desc, target?.host).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                if (grade != null) StatusBadge(t.latGrade(grade), accent)
            }
            Text(
                if (emptyText != null) emptyText else ms(stats?.last),
                style =
                    if (emptyText !=
                        null
                    ) {
                        MaterialTheme.typography.bodyMedium
                    } else {
                        MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
                    },
                color =
                    if (emptyText !=
                        null
                    ) {
                        cs.onSurfaceVariant
                    } else if (stats?.sent ?: 0 > 0 &&
                        stats?.last == null
                    ) {
                        cs.error
                    } else {
                        cs.onSurface
                    },
            )
            LatencyChart(target?.samples.orEmpty(), Modifier.fillMaxWidth().height(84.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(t.latAvg, ms(stats?.avg), Modifier.weight(1f))
                StatTile(t.latJitter, ms(stats?.jitter), Modifier.weight(1f))
                StatTile(t.latLoss, if ((stats?.sent ?: 0) > 0) "${stats?.lossPercent} %" else "–", Modifier.weight(1f))
                StatTile(
                    t.latMinMax,
                    if (stats?.min != null) "${stats.min.roundToInt()}–${stats.max?.roundToInt()}" else "–",
                    Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * One bar per probe over the last [LatencyMonitor.WINDOW] probes, newest on the right. Lost probes
 * are full-height red marks so they stand out.
 */
@Composable
private fun LatencyChart(
    samples: List<Float?>,
    modifier: Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val track = cs.surfaceContainerHighest
    val lost = cs.error
    Canvas(modifier.clip(MaterialTheme.shapes.small).background(track.copy(alpha = 0.5f))) {
        val slots = LatencyMonitor.WINDOW
        val w = size.width / slots
        val ok = samples.filterNotNull().sorted()
        // Scale on the 95th percentile so one spike does not flatten everything else.
        val p95 = if (ok.isEmpty()) 0f else ok[((ok.size - 1) * 0.95f).toInt()]
        val top = maxOf(40f, p95 * 1.25f)
        val start = slots - samples.size
        samples.forEachIndexed { i, v ->
            val x = (start + i) * w
            if (v == null) {
                drawRect(lost.copy(alpha = 0.75f), Offset(x, 0f), Size((w - 1f).coerceAtLeast(1f), size.height))
            } else {
                val h = (v / top).coerceIn(0.03f, 1f) * size.height
                val c =
                    when {
                        v < 30f -> signalColor(-45f)
                        v < 80f -> signalColor(-72f)
                        else -> signalColor(-95f)
                    }
                drawRect(c, Offset(x, size.height - h), Size((w - 1f).coerceAtLeast(1f), h))
            }
        }
    }
}
