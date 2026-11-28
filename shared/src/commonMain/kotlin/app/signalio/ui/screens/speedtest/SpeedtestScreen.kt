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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.signalio.core.util.UnitPrefs
import app.signalio.core.util.speed
import app.signalio.core.util.speedNumber
import app.signalio.core.util.speedUnit
import app.signalio.data.prefs.AppSettings
import app.signalio.data.speedtest.SpeedPhase
import app.signalio.data.speedtest.SpeedTestState
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_fast_forward
import app.signalio.ui.components.SIcon
import app.signalio.ui.theme.LocalUnits
import org.koin.compose.koinInject

private val Scale = listOf(10f, 25f, 50f, 100f, 250f, 500f, 1000f, 2500f)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SpeedtestScreen(
    modifier: Modifier = Modifier,
    test: SpeedTestState = koinInject(),
    settings: AppSettings = koinInject(),
) {
    val s by test.state.collectAsState()
    val serverId by settings.speedServer.state.collectAsState()
    val customDown by settings.customDownloadUrl.state.collectAsState()
    var picker by remember { mutableStateOf(false) }
    val running = s.phase != SpeedPhase.IDLE && s.phase != SpeedPhase.DONE
    val current = when (s.phase) {
        SpeedPhase.UPLOAD -> s.upMbps
        SpeedPhase.DOWNLOAD -> s.downMbps
        SpeedPhase.DONE -> maxOf(s.downMbps, s.upMbps)
        else -> 0f
    }
    val cs = MaterialTheme.colorScheme
    val u = LocalUnits.current
    val server = test.currentServer()
    val serverTitle = if (serverId == "custom") "Custom server" else server.name
    val serverSub = if (serverId == "custom") customDown.ifBlank { "Tap to set a URL" } else server.location
    Column(
        modifier.padding(horizontal = 16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(
            onClick = { if (!running) picker = true },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Server", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    Text(serverTitle, style = MaterialTheme.typography.titleMedium)
                    Text(serverSub, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                }
                Text("Change", style = MaterialTheme.typography.labelLarge, color = cs.primary)
            }
        }
        Card(
            Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = cs.primaryContainer, contentColor = cs.onPrimaryContainer),
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Gauge(current, u, Modifier.fillMaxWidth(0.7f).aspectRatio(1f))
                Text(
                    when (s.phase) {
                        SpeedPhase.IDLE -> "Ready"
                        SpeedPhase.PING -> "Measuring latency..."
                        SpeedPhase.DOWNLOAD -> "Download"
                        SpeedPhase.UPLOAD -> "Upload"
                        SpeedPhase.DONE -> if (s.error != null) "Test failed" else "Done"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                if (running) LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            }
        }
        val message = s.error ?: s.note
        if (message != null) {
            Card(
                Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = if (s.error != null) cs.errorContainer else cs.surfaceContainerHigh,
                    contentColor = if (s.error != null) cs.onErrorContainer else cs.onSurface,
                ),
            ) { Text(message, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Metric("Ping", s.pingMs?.let { "$it ms" } ?: "-", Modifier.weight(1f))
            Metric("Jitter", s.jitterMs?.let { "$it ms" } ?: "-", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Metric("Download", u.speed(s.downMbps), Modifier.weight(1f))
            Metric("Upload", u.speed(s.upMbps), Modifier.weight(1f))
        }
        Button(
            onClick = { if (running) test.stop() else test.start() },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        ) {
            SIcon(Res.drawable.ic_fast_forward, size = 20.dp)
            Text(if (running) "  Stop" else "  Start test")
        }
    }
    if (picker) SpeedServerPicker(settings) { picker = false }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier) {
    Card(
        modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Gauge(value: Float, u: UnitPrefs, modifier: Modifier) {
    val max = Scale.firstOrNull { it >= value * 1.1f } ?: Scale.last()
    val frac by animateFloatAsState((value / max).coerceIn(0f, 1f), spring(dampingRatio = 0.6f, stiffness = 60f), label = "gauge")
    val cs = MaterialTheme.colorScheme
    val track = cs.onPrimaryContainer.copy(alpha = 0.15f)
    val arc = cs.primary
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(260.dp)) {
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
