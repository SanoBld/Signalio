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
package app.signalio.ui.screens.channelrating

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.animation.core.animateFloatAsState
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
import app.signalio.core.model.WifiBand
import app.signalio.data.prefs.AppSettings
import app.signalio.data.repository.ScanRepository
import app.signalio.domain.analysis.ChannelAnalyzer
import app.signalio.ui.components.BandFilterRow
import app.signalio.ui.i18n.LocalStrings
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ChannelratingScreen(
    modifier: Modifier = Modifier,
    repo: ScanRepository = koinInject(),
    analyzer: ChannelAnalyzer = koinInject(),
) {
    val snap by repo.latest.collectAsState()
    val prefs: AppSettings = koinInject()
    val t = LocalStrings.current
    var band by remember { mutableStateOf(prefs.defaultBand.value) }
    val ratings = analyzer.rate(snap.networks, band)
    val best = ratings.maxByOrNull { it.score }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BandFilterRow(band) { band = it }
        if (best != null) {
            Text(t.bestChannel(best.channel, best.apCount, best.score),
                style = MaterialTheme.typography.titleMedium)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(ratings, key = { it.channel }) { r ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(t.channelN(r.channel), Modifier.padding(end = 4.dp))
                    val p by animateFloatAsState(r.score / 10f, label = "score")
                    LinearWavyProgressIndicator(progress = { p }, modifier = Modifier.weight(1f).padding(top = 8.dp))
                    Text(t.apCount(r.apCount))
                }
            }
        }
    }
}
