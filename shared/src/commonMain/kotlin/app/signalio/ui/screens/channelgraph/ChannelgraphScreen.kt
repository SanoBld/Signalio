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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiBand
import app.signalio.core.util.Rssi
import app.signalio.data.repository.ScanRepository
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_info_outline
import app.signalio.ui.components.ChannelChart
import app.signalio.ui.components.ExpressiveChip
import app.signalio.ui.components.ExpressiveShapes
import app.signalio.ui.components.SIcon
import app.signalio.ui.components.signalIconFor
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.forKey
import app.signalio.ui.theme.rememberSeriesPalette
import org.koin.compose.koinInject

@Composable
fun ChannelgraphScreen(
    band: WifiBand,
    modifier: Modifier = Modifier,
    repo: ScanRepository = koinInject(),
) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val snap by repo.latest.collectAsState()
    val palette = rememberSeriesPalette()
    var sel by remember(band) { mutableStateOf<String?>(null) }
    val nets = snap.networks.filter { it.band == band }.sortedByDescending { it.rssi }
    val picked = nets.firstOrNull { it.bssid == sel }
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChannelChart(
            nets,
            band,
            Modifier
                .fillMaxWidth()
                .weight(
                    1f,
                ).padding(horizontal = 16.dp),
            selected = sel,
            onSelect = {
                sel =
                    it
            },
            emptyText = t.noNetworksBand,
        )
        Card(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
        ) {
            Row(
                Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(ExpressiveShapes.cookie9)
                        .background(
                            if (picked !=
                                null
                            ) {
                                palette.forKey(picked.bssid).copy(alpha = 0.22f)
                            } else {
                                cs.secondaryContainer
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (picked !=
                        null
                    ) {
                        SIcon(
                            signalIconFor(Rssi.strength(picked.rssi)),
                            tint = palette.forKey(picked.bssid),
                            size = 22.dp,
                        )
                    } else {
                        SIcon(Res.drawable.ic_info_outline, tint = cs.onSecondaryContainer, size = 22.dp)
                    }
                }
                Text(
                    picked?.let {
                        t.selectedInfo(
                            it.ssid.ifBlank { t.hiddenNetwork },
                            it.rssi,
                            it.channel,
                            it.width.mhz,
                        )
                    }
                        ?: t.hintTapCurve,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        LazyRow(
            Modifier.padding(bottom = 12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(nets, key = { it.bssid }) { n ->
                ExpressiveChip(
                    selected = n.bssid == sel,
                    onClick = { sel = if (sel == n.bssid) null else n.bssid },
                    label = n.ssid.ifBlank { "?" },
                    leading = { Box(Modifier.size(10.dp).background(palette.forKey(n.bssid), CircleShape)) },
                )
            }
        }
    }
}
