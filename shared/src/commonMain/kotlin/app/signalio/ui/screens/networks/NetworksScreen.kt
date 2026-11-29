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
package app.signalio.ui.screens.networks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiBand
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.favoriteKey
import app.signalio.data.repository.ScanRepository
import app.signalio.domain.analysis.InsightEngine
import app.signalio.domain.analysis.Severity
import app.signalio.ui.components.ExpressiveChip
import app.signalio.ui.components.ConnectionCard
import app.signalio.ui.components.HeroCard
import app.signalio.ui.components.NetworkCard
import app.signalio.ui.components.NetworkDetailContent
import app.signalio.ui.components.NetworkDetailSheet
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalIsWide
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NetworksScreen(
    modifier: Modifier = Modifier,
    state: NetworksState = koinInject(),
    settings: AppSettings = koinInject(),
    repo: ScanRepository = koinInject(),
    insightEngine: InsightEngine = koinInject(),
) {
    val t = LocalStrings.current
    val wide = LocalIsWide.current
    val list by state.networks.collectAsState()
    val all by state.allNetworks.collectAsState()
    val band by state.bandFilter.collectAsState()
    val favOnly by state.favoritesOnly.collectAsState()
    val favs by settings.favorites.state.collectAsState()
    val connected by state.connected.collectAsState()
    val conn by state.connection.collectAsState()
    val history by repo.history.collectAsState()
    val compact by settings.compactCards.state.collectAsState()
    val showVendor by settings.showVendor.state.collectAsState()
    var open by remember { mutableStateOf<String?>(null) }

    if (all.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { ContainedLoadingIndicator() }
        return
    }
    val insights = remember(all, connected) { insightEngine.analyze(all, connected) }
    val connNetwork = conn?.let { c -> all.firstOrNull { it.bssid.equals(c.bssid, true) } }
    val sel = open?.let { b -> all.firstOrNull { it.bssid == b } }

    val listUi: @Composable (Modifier) -> Unit = { m ->
        LazyColumn(
            m,
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            item(key = "connection") {
                ConnectionCard(
                    conn, connNetwork,
                    onClick = connNetwork?.let { n -> { open = n.bssid } },
                    modifier = Modifier.padding(bottom = 9.dp),
                )
            }
            item(key = "hero") { HeroCard(all, Modifier.padding(bottom = 9.dp)) }
            if (insights.isNotEmpty()) {
                item(key = "insights") {
                    SettingsGroup(
                        t.insightsTitle,
                        insights.take(4).map {
                            SettingRow(
                                title = t.insightTitle(it),
                                description = t.insightDetail(it),
                                value = if (it.severity == Severity.WARNING) t.warning else null,
                            )
                        },
                        Modifier.padding(bottom = 12.dp),
                    )
                }
            }
            item(key = "filters") {
                LazyRow(Modifier.padding(bottom = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { ExpressiveChip(band == null && !favOnly, { state.setBand(null); state.setFavoritesOnly(false) }, t.all) }
                    item { ExpressiveChip(favOnly, { state.setFavoritesOnly(!favOnly) }, t.favorites) }
                    items(listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6)) { b ->
                        ExpressiveChip(band == b, { state.setBand(if (band == b) null else b) }, b.label)
                    }
                }
            }
            if (list.isEmpty()) {
                item(key = "empty") { Text(t.noMatch, Modifier.padding(16.dp)) }
            }
            itemsIndexed(list, key = { _, n -> n.bssid }) { i, n ->
                var shown by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(i.coerceAtMost(8) * 45L)
                    shown = true
                }
                AnimatedVisibility(shown, Modifier.animateItem(), enter = fadeIn() + slideInVertically { it / 5 }) {
                    NetworkCard(
                        n = n,
                        favorite = favoriteKey(n) in favs,
                        connected = n.bssid.equals(connected, true),
                        onClick = { open = n.bssid },
                        onFavorite = { settings.toggleFavorite(n) },
                        first = i == 0,
                        last = i == list.lastIndex,
                        compact = compact,
                        showVendor = showVendor,
                    )
                }
            }
        }
    }

    if (wide) {
        Row(modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listUi(Modifier.weight(1f).fillMaxHeight())
            Card(
                Modifier.weight(1f).fillMaxHeight().padding(top = 4.dp, bottom = 24.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                if (sel != null) {
                    Box(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
                        NetworkDetailContent(
                            n = sel, all = all, history = history,
                            favorite = favoriteKey(sel) in favs,
                            connected = sel.bssid.equals(connected, true),
                            onFavorite = { settings.toggleFavorite(sel) },
                            onSelectAp = { open = it.bssid },
                        )
                    }
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(t.selectNetwork, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    } else {
        listUi(modifier.padding(horizontal = 16.dp))
        if (sel != null) {
            NetworkDetailSheet(
                n = sel, all = all, history = history,
                favorite = favoriteKey(sel) in favs,
                connected = sel.bssid.equals(connected, true),
                onFavorite = { settings.toggleFavorite(sel) },
                onDismiss = { open = null },
                onSelectAp = { open = it.bssid },
            )
        }
    }
}
