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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Rssi

@Composable
fun NetworkCard(n: WifiNetwork, modifier: Modifier = Modifier) {
    ElevatedCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(n.ssid.ifBlank { "(hidden)" }, style = MaterialTheme.typography.titleMedium)
                Text("${n.rssi} dBm", style = MaterialTheme.typography.labelLarge)
            }
            LinearProgressIndicator(progress = { Rssi.percent(n.rssi) / 100f }, modifier = Modifier.fillMaxWidth())
            Text(
                "${n.band.label} · ch ${n.channel} · ${n.width.mhz} MHz · ${n.security}\n${n.bssid}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
