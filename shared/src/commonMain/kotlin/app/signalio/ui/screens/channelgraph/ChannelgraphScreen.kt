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
package app.signalio.ui.screens.channelgraph

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.data.prefs.AppSettings
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.components.BandFilterRow
import app.signalio.ui.components.ChannelChart
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.forKey
import app.signalio.ui.theme.rememberSeriesPalette
import org.koin.compose.koinInject

@Composable
fun ChannelgraphScreen(modifier: Modifier = Modifier, repo: ScanRepository = koinInject()) {
    val prefs: AppSettings = koinInject()
    val t = LocalStrings.current
    val snap by repo.latest.collectAsState()
    val palette = rememberSeriesPalette()
    var band by remember { mutableStateOf(prefs.defaultBand.value) }
    var sel by remember { mutableStateOf<String?>(null) }
    val nets = snap.networks.filter { it.band == band }.sortedByDescending { it.rssi }
    val picked = nets.firstOrNull { it.bssid == sel }
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BandFilterRow(band) { band = it; sel = null }
        ChannelChart(nets, band, Modifier.fillMaxWidth().weight(1f), selected = sel, onSelect = { sel = it }, emptyText = t.noNetworksBand)
        Text(
            picked?.let { t.selectedInfo(it.ssid.ifBlank { t.hiddenNetwork }, it.rssi, it.channel, it.width.mhz) }
                ?: t.hintTapCurve,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(nets, key = { it.bssid }) { n ->
                FilterChip(
                    selected = n.bssid == sel,
                    onClick = { sel = if (sel == n.bssid) null else n.bssid },
                    label = { Text(n.ssid.ifBlank { "?" }) },
                    leadingIcon = { Box(Modifier.size(10.dp).background(palette.forKey(n.bssid), CircleShape)) },
                )
            }
        }
    }
}
