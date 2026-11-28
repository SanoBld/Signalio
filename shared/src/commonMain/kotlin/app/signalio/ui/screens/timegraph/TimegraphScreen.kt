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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.components.colorFor
import org.koin.compose.koinInject

@Composable
fun TimegraphScreen(modifier: Modifier = Modifier, repo: ScanRepository = koinInject()) {
    val history by repo.history.collectAsState()
    val latest = history.lastOrNull()?.networks.orEmpty().sortedByDescending { it.rssi }.take(5)
    val grid = MaterialTheme.colorScheme.outlineVariant
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(Modifier.fillMaxWidth().weight(1f)) {
            fun y(dbm: Int) = size.height - ((dbm.coerceIn(-100, -30) + 100) / 70f) * size.height
            listOf(-90, -70, -50).forEach { d ->
                drawLine(grid, androidx.compose.ui.geometry.Offset(0f, y(d)), androidx.compose.ui.geometry.Offset(size.width, y(d)))
            }
            val span = (history.size - 1).coerceAtLeast(1)
            latest.forEach { n ->
                val path = Path()
                var pen = false
                history.forEachIndexed { i, snap ->
                    val p = snap.networks.firstOrNull { it.bssid == n.bssid }
                    if (p == null) {
                        pen = false
                    } else {
                        val px = i.toFloat() / span * size.width
                        if (pen) path.lineTo(px, y(p.rssi)) else path.moveTo(px, y(p.rssi))
                        pen = true
                    }
                }
                drawPath(path, colorFor(n.bssid), style = Stroke(width = 4f))
            }
        }
        latest.forEach { n ->
            Text("${n.ssid.ifBlank { "?" }}  ${n.rssi} dBm", color = colorFor(n.bssid))
        }
    }
}
