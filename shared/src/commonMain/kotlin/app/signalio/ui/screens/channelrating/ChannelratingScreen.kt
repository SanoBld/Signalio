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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiBand
import app.signalio.data.repository.ScanRepository
import app.signalio.domain.analysis.ChannelAnalyzer
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.Pill
import app.signalio.ui.components.ProgressBar
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings
import org.koin.compose.koinInject

private fun score1(v: Float): String = ((v * 10f).toInt() / 10.0).toString()

@Composable
fun ChannelratingScreen(
    band: WifiBand,
    modifier: Modifier = Modifier,
    repo: ScanRepository = koinInject(),
    analyzer: ChannelAnalyzer = koinInject(),
) {
    val snap by repo.latest.collectAsState()
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val ratings = analyzer.rate(snap.networks, band)
    val sorted =
        ratings.sortedWith(
            compareByDescending<app.signalio.core.model.ChannelRating> {
                it.score
            }.thenBy { it.apCount },
        )
    val best = sorted.firstOrNull()
    val alt = sorted.getOrNull(1)
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState(),
            ).padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (best != null) {
            ExpressiveCard(
                Modifier.fillMaxWidth(),
                restingCorner = 32.dp,
                colors =
                    CardDefaults.cardColors(
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer,
                    ),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Pill(t.recommended, container = cs.primary, content = cs.onPrimary)
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${best.channel}", style = MaterialTheme.typography.displayMedium)
                        Text(
                            t.channelN(best.channel),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    Text(
                        t.bestChannel(best.channel, best.apCount, best.score),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (alt != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Pill(
                                "${t.bestAlternative}: ${t.channelN(alt.channel)}",
                                container = cs.onPrimaryContainer.copy(alpha = 0.12f),
                                content = cs.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }
        SettingsGroup(
            t.viewRating,
            ratings.map { r ->
                SettingRow(
                    title = t.channelN(r.channel),
                    description = t.apCount(r.apCount),
                    value = score1(r.score),
                    bottom = {
                        ProgressBar(
                            progress = { (r.score / 10f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                )
            },
        )
    }
}
