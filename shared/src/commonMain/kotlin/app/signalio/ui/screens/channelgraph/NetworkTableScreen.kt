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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.components.shortStandard
import app.signalio.ui.i18n.LocalStrings
import org.koin.compose.koinInject

private val Widths = listOf(150, 140, 64, 44, 64, 64, 64, 96, 72, 170)

/** Dense access point table: every scanned AP with all its radio parameters (professional overview). */
@Composable
fun NetworkTableScreen(
    modifier: Modifier = Modifier,
    repo: ScanRepository = koinInject(),
) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val snap by repo.latest.collectAsState()
    val nets = snap.networks.sortedByDescending { it.rssi }
    val total = Widths.sum().dp
    val header =
        listOf(t.networkName, "BSSID", t.band, t.channelShort, "MHz", t.width, "dBm", t.security, "Wi-Fi", t.vendor)
    Column(
        modifier
            .fillMaxSize()
            .padding(
                horizontal = 16.dp,
            ).padding(
                bottom = 12.dp,
            ).clip(
                androidx.compose.foundation.shape
                    .RoundedCornerShape(10.dp),
            ).background(cs.surfaceContainerLow),
    ) {
        Column(Modifier.horizontalScroll(rememberScrollState())) {
            Row(Modifier.width(total).background(cs.secondaryContainer)) {
                header.forEachIndexed { i, h ->
                    Cell(
                        h,
                        Widths[i],
                        bold = true,
                        color = cs.onSecondaryContainer,
                        first =
                            i == 0,
                        last = i == Widths.lastIndex,
                    )
                }
            }
            LazyColumn(Modifier.width(total)) {
                itemsIndexed(nets, key = { _, n -> n.bssid }) { idx, n ->
                    val cells =
                        listOf(
                            n.ssid.ifBlank { t.hiddenNetwork },
                            n.bssid,
                            n.band.label,
                            "${n.channel}",
                            "${n.frequencyMhz}",
                            "${n.width.mhz}",
                            "${n.rssi}",
                            n.security.ifBlank {
                                "-"
                            },
                            shortStandard(n.standard).ifBlank { "-" },
                            n.vendor.ifBlank { "-" },
                        )
                    Row(
                        Modifier.width(total).background(
                            if (idx % 2 ==
                                0
                            ) {
                                cs.surfaceContainerLow
                            } else {
                                cs.surfaceContainer
                            },
                        ),
                    ) {
                        cells.forEachIndexed { i, c ->
                            Cell(
                                c,
                                Widths[i],
                                color = cs.onSurface,
                                first = i == 0,
                                last =
                                    i == Widths.lastIndex,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Cell(
    text: String,
    w: Int,
    bold: Boolean = false,
    color: androidx.compose.ui.graphics.Color,
    first: Boolean = false,
    last: Boolean = false,
) {
    Text(
        text,
        Modifier
            .width((w + (if (first) 8 else 0) + (if (last) 8 else 0)).dp)
            .padding(start = if (first) 16.dp else 8.dp, end = if (last) 16.dp else 8.dp, top = 9.dp, bottom = 9.dp),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (bold) FontWeight.Bold else null,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
