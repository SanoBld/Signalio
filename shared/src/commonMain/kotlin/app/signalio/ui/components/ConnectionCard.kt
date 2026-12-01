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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.signalio.core.model.ConnectionInfo
import app.signalio.core.model.SignalStrength
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Channels
import app.signalio.core.util.Rssi
import app.signalio.core.util.signal
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_signal_wifi_0_bar
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalUnits

@Composable
fun ConnectionCard(
    conn: ConnectionInfo?,
    network: WifiNetwork?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val t = LocalStrings.current
    val u = LocalUnits.current
    val cs = MaterialTheme.colorScheme
    if (conn == null) {
        Card(
            modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
        ) {
            Row(
                Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SIcon(Res.drawable.ic_signal_wifi_0_bar, tint = cs.onSurfaceVariant, size = 32.dp)
                Column {
                    Text(t.notConnected, style = MaterialTheme.typography.titleMedium)
                    Text(t.notConnectedHint, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                }
            }
        }
        return
    }
    val rssi = conn.rssi ?: network?.rssi
    val strength = rssi?.let { Rssi.strength(it) } ?: SignalStrength.TWO
    val freq = conn.frequencyMhz ?: network?.frequencyMhz
    val standard = conn.standard.ifBlank { network?.standard.orEmpty() }
    val subtitle =
        listOfNotNull(
            standard.takeIf { it.isNotBlank() }?.let { shortStandard(it) },
            freq?.let { Channels.bandOf(it).label },
            (conn.channel ?: network?.channel)?.let { "${t.channelShort} $it" },
            network?.let { "${it.width.mhz} MHz" },
        ).joinToString(" - ")
    val rows =
        listOfNotNull(
            conn.linkSpeedMbps?.let { t.linkSpeed to "$it Mbps" },
            if (conn.txMbps != null && conn.rxMbps != null) t.linkSpeed to t.txRx(conn.txMbps, conn.rxMbps) else null,
            conn.ip.takeIf { it.isNotBlank() }?.let { t.ipAddress to it },
            conn.gateway.takeIf { it.isNotBlank() }?.let { t.gateway to it },
            conn.dns.takeIf { it.isNotBlank() }?.let { t.dns to it },
            conn.security
                .ifBlank { network?.security.orEmpty() }
                .takeIf { it.isNotBlank() }
                ?.let { t.security to it },
            network?.vendor?.takeIf { it.isNotBlank() }?.let { t.vendor to it },
            conn.bssid.takeIf { it.isNotBlank() }?.let { t.bssid to it },
        )
    ExpressiveCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = cs.primaryContainer, contentColor = cs.onPrimaryContainer),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                SIcon(signalIconFor(strength), size = 36.dp)
                Column(Modifier.weight(1f)) {
                    Text(t.connectionTitle, style = MaterialTheme.typography.labelLarge)
                    Text(
                        conn.ssid.ifBlank { network?.ssid ?: t.nameUnavailable },
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                }
                if (rssi != null) Text(u.signal(rssi), style = MaterialTheme.typography.titleMedium)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { (k, v) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            k,
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.onPrimaryContainer.copy(alpha = 0.75f),
                        )
                        Text(v, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
        }
    }
}
