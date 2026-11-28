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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.signalio.core.model.SignalStrength
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Rssi
import app.signalio.core.util.distance
import app.signalio.core.util.estimateDistanceMeters
import app.signalio.core.util.signal
import app.signalio.ui.theme.LocalUnits

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NetworkCard(n: WifiNetwork, modifier: Modifier = Modifier, first: Boolean = true, last: Boolean = true) {
    val u = LocalUnits.current
    var expanded by remember { mutableStateOf(false) }
    val strength = Rssi.strength(n.rssi)
    val cs = MaterialTheme.colorScheme
    val progress by animateFloatAsState(
        Rssi.percent(n.rssi) / 100f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        label = "rssi",
    )
    val badge by animateColorAsState(
        when (strength) {
            SignalStrength.FOUR, SignalStrength.THREE -> cs.primaryContainer
            SignalStrength.TWO -> cs.secondaryContainer
            SignalStrength.ONE -> cs.tertiaryContainer
            SignalStrength.ZERO -> cs.errorContainer
        },
        label = "badge",
    )
    Card(
        onClick = { expanded = !expanded },
        modifier = modifier.fillMaxWidth().animateContentSize(spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow)),
        shape = segmentedGroupShape(first, last, false),
        colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(badge), contentAlignment = Alignment.Center) {
                    SIcon(signalIconFor(strength))
                }
                Column(Modifier.weight(1f)) {
                    Text(n.ssid.ifBlank { "(hidden)" }, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${n.band.label} - channel ${n.channel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
                Text(u.signal(n.rssi), style = MaterialTheme.typography.titleSmall, color = cs.primary)
            }
            LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            AnimatedVisibility(expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailRow("BSSID", n.bssid)
                    DetailRow("Frequency", "${n.frequencyMhz} MHz")
                    DetailRow("Width", "${n.width.mhz} MHz")
                    DetailRow("Est. distance", u.distance(estimateDistanceMeters(n.rssi, n.frequencyMhz)))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SIcon(lockIconFor(n.security), size = 18.dp, tint = cs.onSurfaceVariant)
                        Text(n.security, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
