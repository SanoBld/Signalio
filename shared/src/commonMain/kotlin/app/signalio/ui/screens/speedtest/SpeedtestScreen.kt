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
package app.signalio.ui.screens.speedtest

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.signalio.core.util.UnitPrefs
import app.signalio.core.util.formatDateTime
import app.signalio.core.util.speed
import app.signalio.core.util.speedNumber
import app.signalio.core.util.speedUnit
import app.signalio.data.prefs.AppSettings
import app.signalio.data.speedtest.SpeedPhase
import app.signalio.data.speedtest.SpeedState
import app.signalio.data.speedtest.SpeedTestState
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_check
import app.signalio.shared.res.ic_fast_forward
import app.signalio.ui.components.Pill
import app.signalio.ui.components.SIcon
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.i18n.Strings
import app.signalio.ui.theme.LocalIsWide
import app.signalio.ui.theme.LocalUnits
import org.koin.compose.koinInject

private val Scale = listOf(10f, 25f, 50f, 100f, 250f, 500f, 1000f, 2500f)

@Composable
fun SpeedtestScreen(
    modifier: Modifier = Modifier,
    test: SpeedTestState = koinInject(),
    settings: AppSettings = koinInject(),
) {
    val t = LocalStrings.current
    val u = LocalUnits.current
    val wide = LocalIsWide.current
    val s by test.state.collectAsState()
    val serverId by settings.speedServer.state.collectAsState()
    val customDown by settings.customDownloadUrl.state.collectAsState()
    val history by settings.speedHistory.state.collectAsState()
    var picker by remember { mutableStateOf(false) }
    val running = s.phase != SpeedPhase.IDLE && s.phase != SpeedPhase.DONE
    val finishedOk = s.phase == SpeedPhase.DONE && s.error == null && s.downMbps > 0f
    val server = test.currentServer()
    val serverTitle = if (serverId == "custom") t.customServer else server.name
    val serverSub = if (serverId == "custom") customDown.ifBlank { t.tapToSetUrl } else t.country(server.location)

    val left: @Composable () -> Unit = {
        ServerCard(serverTitle, serverSub, enabled = !running) { picker = true }
        GaugeCard(s, running, u, t)
        Button(
            onClick = { if (running) test.stop() else test.start() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            SIcon(Res.drawable.ic_fast_forward, size = 22.dp)
            Text("  " + if (running) t.stopTest else t.startTest, style = MaterialTheme.typography.titleMedium)
        }
    }
    val right: @Composable () -> Unit = {
        MessageCard(s, t)
        if (finishedOk) ResultCard(s, u, t)
        if (!finishedOk) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Metric(t.download, u.speed(s.downMbps), Modifier.weight(1f))
            Metric(t.upload, u.speed(s.upMbps), Modifier.weight(1f))
        }
        if (!finishedOk) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Metric(t.ping, s.pingMs?.let { "$it ms" } ?: "-", Modifier.weight(1f))
            Metric(t.jitter, s.jitterMs?.let { "$it ms" } ?: "-", Modifier.weight(1f))
        }
        if (finishedOk) {
            DetailsGroup(s, u, t)
            UsageGroup(s, t)
        }
        HistoryGroup(settings, history.map { it }, u, t)
    }

    if (wide) {
        Row(modifier.fillMaxSize().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) { left() }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) { right() }
        }
    } else {
        Column(
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            left()
            right()
        }
    }
    if (picker) SpeedServerPicker(settings) { picker = false }
}

@Composable
private fun ServerCard(title: String, sub: String, enabled: Boolean, onClick: () -> Unit) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = cs.surfaceContainerHigh,
            disabledContainerColor = cs.surfaceContainerHigh,
            disabledContentColor = cs.onSurface,
        ),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t.server, style = MaterialTheme.typography.labelLarge, color = cs.primary)
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(sub, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, maxLines = 1)
            }
            if (enabled) Text(t.change, style = MaterialTheme.typography.labelLarge, color = cs.primary)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GaugeCard(s: SpeedState, running: Boolean, u: UnitPrefs, t: Strings) {
    val cs = MaterialTheme.colorScheme
    val current = when (s.phase) {
        SpeedPhase.UPLOAD -> s.upMbps
        SpeedPhase.DOWNLOAD -> s.downMbps
        SpeedPhase.DONE -> maxOf(s.downMbps, s.upMbps)
        else -> 0f
    }
    Card(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = cs.primaryContainer, contentColor = cs.onPrimaryContainer),
    ) {
        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Stepper(s, t)
            Gauge(current, u, Modifier.fillMaxWidth(0.62f).aspectRatio(1f))
            Text(
                when (s.phase) {
                    SpeedPhase.IDLE -> t.ready
                    SpeedPhase.PING -> t.measuringLatency
                    SpeedPhase.DOWNLOAD -> t.download
                    SpeedPhase.UPLOAD -> t.upload
                    SpeedPhase.DONE -> if (s.error != null) t.testFailed else t.done
                },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            if (running) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            if (s.downSamples.size > 1 || s.upSamples.size > 1) {
                Text(t.liveSpeed, style = MaterialTheme.typography.labelLarge, modifier = Modifier.fillMaxWidth())
                SpeedChart(s.downSamples, s.upSamples, cs.onPrimaryContainer, cs.tertiary, Modifier.fillMaxWidth().height(90.dp))
            }
        }
    }
}

@Composable
private fun Stepper(s: SpeedState, t: Strings) {
    val cs = MaterialTheme.colorScheme
    val steps = listOf(SpeedPhase.PING to t.ping, SpeedPhase.DOWNLOAD to t.download, SpeedPhase.UPLOAD to t.upload)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        steps.forEach { (p, label) ->
            val level = when {
                s.phase == SpeedPhase.DONE && s.error == null -> 2
                s.phase == SpeedPhase.DONE -> 0
                s.phase.ordinal > p.ordinal -> 2
                s.phase == p -> 1
                else -> 0
            }
            val bg by animateColorAsState(
                when (level) {
                    1 -> cs.primary
                    2 -> cs.onPrimaryContainer.copy(alpha = 0.18f)
                    else -> cs.onPrimaryContainer.copy(alpha = 0.08f)
                },
                label = "step",
            )
            Surface(
                Modifier.weight(1f),
                shape = CircleShape,
                color = bg,
                contentColor = if (level == 1) cs.onPrimary else cs.onPrimaryContainer,
            ) {
                Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    if (level == 2) {
                        SIcon(Res.drawable.ic_check, size = 16.dp)
                        Text(" ")
                    }
                    Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun SpeedChart(down: List<Float>, up: List<Float>, downColor: Color, upColor: Color, modifier: Modifier) {
    Canvas(modifier) {
        val peak = maxOf(down.maxOrNull() ?: 0f, up.maxOrNull() ?: 0f, 1f)
        fun line(values: List<Float>, color: Color) {
            if (values.size < 2) return
            val span = (values.size - 1).toFloat()
            val pts = values.mapIndexed { i, v -> Offset(i / span * size.width, size.height - (v / peak) * size.height * 0.92f) }
            val path = Path().apply {
                moveTo(pts[0].x, pts[0].y)
                for (i in 1 until pts.size) {
                    val a = pts[i - 1]
                    val b = pts[i]
                    val mx = (a.x + b.x) / 2f
                    cubicTo(mx, a.y, mx, b.y, b.x, b.y)
                }
            }
            val fill = Path().apply {
                addPath(path)
                lineTo(pts.last().x, size.height)
                lineTo(pts.first().x, size.height)
                close()
            }
            drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.3f), color.copy(alpha = 0f))))
            drawPath(path, color, style = Stroke(width = 5f, cap = StrokeCap.Round))
        }
        line(down, downColor)
        line(up, upColor)
    }
}

@Composable
private fun MessageCard(s: SpeedState, t: Strings) {
    val cs = MaterialTheme.colorScheme
    val text = when {
        s.error != null -> s.error + ". " + t.tryAnotherServer
        s.note == "upload_unsupported" -> t.uploadUnsupported
        s.note != null && s.note.startsWith("upload_failed:") -> t.uploadFailed(s.note.removePrefix("upload_failed:"))
        else -> null
    } ?: return
    val isError = s.error != null
    Card(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isError) cs.errorContainer else cs.surfaceContainerHigh,
            contentColor = if (isError) cs.onErrorContainer else cs.onSurface,
        ),
    ) { Text(text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium) }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier) {
    Card(
        modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

private fun level(value: Float, vararg limits: Float): Int = limits.count { value >= it }

private fun rating(level: Int, t: Strings) = when (level) {
    3 -> t.ratingExcellent
    2 -> t.ratingGood
    1 -> t.ratingFair
    else -> t.ratingPoor
}

private fun latencyLevel(ping: Int, jitter: Int, a: Int, aj: Int, b: Int, bj: Int, c: Int): Int = when {
    ping <= a && jitter <= aj -> 3
    ping <= b && jitter <= bj -> 2
    ping <= c -> 1
    else -> 0
}

@Composable
private fun UsageGroup(s: SpeedState, t: Strings) {
    val ping = s.pingMs ?: 999
    val jitter = s.jitterMs ?: 99
    SettingsGroup(
        t.usageTitle,
        listOf(
            SettingRow(t.usage4k, value = rating(level(s.downMbps, 8f, 15f, 25f), t), dense = true),
            SettingRow(t.usageHd, value = rating(level(s.downMbps, 3f, 5f, 8f), t), dense = true),
            SettingRow(t.usageBrowse, value = rating(level(s.downMbps, 1f, 2f, 5f), t), dense = true),
            SettingRow(t.usageCalls, value = rating(latencyLevel(ping, jitter, 50, 15, 100, 30, 200), t), dense = true),
            SettingRow(t.usageGaming, value = rating(latencyLevel(ping, jitter, 30, 10, 60, 20, 100), t), dense = true),
        ),
    )
}

@Composable
private fun HistoryGroup(settings: AppSettings, history: List<app.signalio.data.speedtest.SpeedResult>, u: UnitPrefs, t: Strings) {
    if (history.isEmpty()) {
        Text(t.historyEmpty, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    SettingsGroup(
        t.historyTitle,
        history.take(8).map { r ->
            SettingRow(
                title = "${t.download} ${u.speedNumber(r.down)} / ${t.upload} ${u.speedNumber(r.up)} ${u.speedUnit()}",
                description = "${formatDateTime(r.ts)} - ${r.server} - ${t.ping} ${r.pingMs} ms",
                dense = true,
            )
        },
    )
    TextButton({ settings.speedHistory.value = emptyList() }) { Text(t.clearHistory) }
}

@Composable
private fun Gauge(value: Float, u: UnitPrefs, modifier: Modifier) {
    val max = Scale.firstOrNull { it >= value * 1.1f } ?: Scale.last()
    val frac by animateFloatAsState((value / max).coerceIn(0f, 1f), spring(dampingRatio = 0.6f, stiffness = 60f), label = "gauge")
    val cs = MaterialTheme.colorScheme
    val track = cs.onPrimaryContainer.copy(alpha = 0.15f)
    val arc = cs.primary
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = 26f
            val d = Size(size.width - w, size.height - w)
            val tl = Offset(w / 2, w / 2)
            drawArc(track, 135f, 270f, false, tl, d, style = Stroke(w, cap = StrokeCap.Round))
            drawArc(arc, 135f, 270f * frac, false, tl, d, style = Stroke(w, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(u.speedNumber(value), style = MaterialTheme.typography.displayMedium)
            Text(u.speedUnit(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun BigStat(label: String, value: String, unit: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.displaySmall)
        Text(unit, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun ResultCard(s: SpeedState, u: UnitPrefs, t: Strings) {
    val cs = MaterialTheme.colorScheme
    Card(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = cs.tertiaryContainer, contentColor = cs.onTertiaryContainer),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(t.resultTitle, style = MaterialTheme.typography.labelLarge)
            Row(Modifier.fillMaxWidth()) {
                BigStat(t.download, u.speedNumber(s.downMbps), u.speedUnit(), Modifier.weight(1f))
                BigStat(t.upload, if (s.upMbps > 0f) u.speedNumber(s.upMbps) else "-", u.speedUnit(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val bg = cs.onTertiaryContainer.copy(alpha = 0.12f)
                s.pingMs?.let { Pill("${t.ping} $it ms", container = bg, content = cs.onTertiaryContainer) }
                s.jitterMs?.let { Pill("${t.jitter} $it ms", container = bg, content = cs.onTertiaryContainer) }
            }
        }
    }
}

@Composable
private fun DetailsGroup(s: SpeedState, u: UnitPrefs, t: Strings) {
    val rows = buildList {
        if (s.serverHost.isNotBlank()) add(SettingRow(t.serverHost, value = s.serverHost, dense = true))
        if (s.serverColo.isNotBlank()) add(SettingRow(t.serverLocation, value = s.serverColo, dense = true))
        if (s.publicIp.isNotBlank()) add(SettingRow(t.publicIp, value = s.publicIp, dense = true))
        s.pingMinMs?.let { add(SettingRow(t.pingMin, value = "$it ms", dense = true)) }
        s.pingAvgMs?.let { add(SettingRow(t.pingAvg, value = "$it ms", dense = true)) }
        s.pingMaxMs?.let { add(SettingRow(t.pingMax, value = "$it ms", dense = true)) }
        add(SettingRow("${t.download} - ${t.avgSpeed}", value = u.speed(s.downMbps), dense = true))
        add(SettingRow("${t.download} - ${t.peakSpeed}", value = u.speed(s.downPeak), dense = true))
        add(SettingRow("${t.download} - ${t.dataUsed}", value = t.dataSize(s.downBytes), dense = true))
        if (s.upBytes > 0L) {
            add(SettingRow("${t.upload} - ${t.avgSpeed}", value = u.speed(s.upMbps), dense = true))
            add(SettingRow("${t.upload} - ${t.peakSpeed}", value = u.speed(s.upPeak), dense = true))
            add(SettingRow("${t.upload} - ${t.dataUsed}", value = t.dataSize(s.upBytes), dense = true))
        }
        if (s.durationMs > 0L) add(SettingRow(t.totalTime, value = "${s.durationMs / 100 / 10.0} s", dense = true))
    }
    SettingsGroup(t.secSpeedDetails, rows)
}
