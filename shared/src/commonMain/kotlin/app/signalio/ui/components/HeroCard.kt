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

import app.signalio.ui.theme.orSnap
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Rssi
import app.signalio.core.util.signal
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalUnits
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_wifi_tethering

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HeroCard(networks: List<WifiNetwork>, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val u = LocalUnits.current
    val t = LocalStrings.current
    val count by animateIntAsState(networks.size, tween<Int>(600).orSnap(), label = "count")
    val best = networks.maxByOrNull { it.rssi }
    Card(
        modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = cs.primaryContainer, contentColor = cs.onPrimaryContainer),
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SIcon(Res.drawable.ic_wifi_tethering, size = 32.dp)
                Text("$count", style = MaterialTheme.typography.displaySmall)
                Text(t.networksNearby, style = MaterialTheme.typography.titleMedium)
            }
            if (best != null) {
                Text(
                    t.strongest(best.ssid.ifBlank { t.hiddenNetwork }, u.signal(best.rssi)),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6).forEach { b ->
                    val c = networks.count { it.band == b }
                    SignalChip("${b.label}: $c")
                }
            }
            ProgressBar(progress = { (best?.let { Rssi.percent(it.rssi) } ?: 0) / 100f }, modifier = Modifier.fillMaxWidth())
        }
    }
}
