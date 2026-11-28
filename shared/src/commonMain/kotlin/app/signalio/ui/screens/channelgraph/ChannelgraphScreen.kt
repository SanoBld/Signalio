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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiBand
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.components.BandFilterRow
import app.signalio.ui.components.ChannelChart
import org.koin.compose.koinInject

@Composable
fun ChannelgraphScreen(modifier: Modifier = Modifier, repo: ScanRepository = koinInject()) {
    val snap by repo.latest.collectAsState()
    var band by remember { mutableStateOf(WifiBand.GHZ_2_4) }
    Column(modifier.fillMaxSize().padding(16.dp)) {
        BandFilterRow(band) { band = it }
        ChannelChart(
            snap.networks.filter { it.band == band }, band,
            Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp),
        )
    }
}
