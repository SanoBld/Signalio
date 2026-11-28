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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.core.model.ScanSnapshot
import app.signalio.core.model.SignalStrength
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Rssi
import app.signalio.core.util.distance
import app.signalio.core.util.estimateDistanceMeters
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_star
import app.signalio.shared.res.ic_star_outline
import app.signalio.ui.theme.LocalUnits
import app.signalio.ui.theme.forKey
import app.signalio.ui.theme.rememberSeriesPalette
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs

private fun qualityLabel(s: SignalStrength) = when (s) {
    SignalStrength.FOUR -> "Excellent"
    SignalStrength.THREE -> "Good"
    SignalStrength.TWO -> "Fair"
    SignalStrength.ONE -> "Weak"
    SignalStrength.ZERO -> "Very weak"
}

private fun clock(ms: Long): String {
    if (ms <= 0L) return "-"
    val t = Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${t.hour.toString().padStart(2, '0')}:${t.minute.toString().padStart(2, '0')}:${t.second.toString().padStart(2, '0')}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkDetailSheet(
    n: WifiNetwork,
    all: List<WifiNetwork>,
    history: List<ScanSnapshot>,
    favorite: Boolean,
    connected: Boolean,
    onFavorite: () -> Unit,
    onDismiss: () -> Unit,
) {
    val u = LocalUnits.current
    val cs = MaterialTheme.colorScheme
    val palette = rememberSeriesPalette()
    val strength = Rssi.strength(n.rssi)
    val half = n.width.mhz / 2
    val centerFreq = if (n.centerFreq0 > 0) n.centerFreq0 else n.frequencyMhz
    val sameChannel = all.count { it.bssid != n.bssid && it.band == n.band && it.channel == n.channel }
    val reach = if (n.band == WifiBand.GHZ_2_4) 4 else 0
    val overlapping = all.count { it.bssid != n.bssid && it.band == n.band && abs(it.channel - n.channel) <= reach }
    val sameName = if (n.ssid.isBlank()) 0 else all.count { it.ssid == n.ssid }
    val series = history.map { snap -> snap.networks.firstOrNull { it.bssid == n.bssid }?.rssi }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(n.ssid.ifBlank { "(hidden network)" }, style = MaterialTheme.typography.headlineSmall)
                    Text(n.bssid, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                }
                IconButton(onFavorite) {
                    SIcon(
                        if (favorite) Res.drawable.ic_star else Res.drawable.ic_star_outline,
                        tint = if (favorite) cs.tertiary else cs.onSurfaceVariant,
                        size = 28.dp,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (connected) Pill("Connected", container = cs.primary, content = cs.onPrimary)
                Pill(qualityLabel(strength))
                Pill(n.band.label)
            }
            Card(
                Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Signal history", style = MaterialTheme.typography.titleSmall)
                    Sparkline(series, palette.forKey(n.bssid), Modifier.fillMaxWidth().height(90.dp))
                }
            }
            SettingsGroup(
                "Signal",
                listOf(
                    SettingRow("Strength", value = "${n.rssi} dBm / ${Rssi.percent(n.rssi)}%", dense = true),
                    SettingRow("Quality", value = qualityLabel(strength), dense = true),
                    SettingRow("Estimated distance", value = u.distance(estimateDistanceMeters(n.rssi, n.frequencyMhz)), dense = true),
                    SettingRow("Last seen", value = clock(n.timestampMs), dense = true),
                ),
            )
            SettingsGroup(
                "Network",
                listOf(
                    SettingRow("Vendor", value = n.vendor.ifBlank { "Unknown" }, dense = true),
                    SettingRow("Security", value = n.security.ifBlank { "Unknown" }, description = n.capabilities.ifBlank { null }, dense = true),
                    SettingRow("Wi-Fi standard", value = n.standard.ifBlank { "Unknown" }, dense = true),
                    SettingRow("Access points with this name", value = "$sameName", dense = true),
                ),
            )
            SettingsGroup(
                "Channel",
                listOf(
                    SettingRow("Band", value = n.band.label, dense = true),
                    SettingRow("Channel", value = "${n.channel}", dense = true),
                    SettingRow("Frequency", value = "${n.frequencyMhz} MHz", dense = true),
                    SettingRow("Center frequency", value = "$centerFreq MHz", dense = true),
                    SettingRow("Frequency range", value = "${centerFreq - half} - ${centerFreq + half} MHz", dense = true),
                    SettingRow("Width", value = "${n.width.mhz} MHz", dense = true),
                    SettingRow("Networks on this channel", value = "$sameChannel", dense = true),
                    SettingRow("Overlapping networks", value = "$overlapping", dense = true),
                ),
            )
        }
    }
}
