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

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import app.signalio.core.export.buildPdf
import app.signalio.core.export.networksCsv
import app.signalio.core.export.networksJson
import app.signalio.core.export.networksText
import app.signalio.core.export.reportLines
import app.signalio.core.model.WifiBand
import app.signalio.core.share.rememberShareActions
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.NetworkSort
import app.signalio.data.prefs.favoriteKey
import app.signalio.data.repository.ScanRepository
import app.signalio.domain.analysis.InsightEngine
import app.signalio.domain.analysis.Severity
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_download
import app.signalio.shared.res.ic_share
import app.signalio.ui.components.ConnectionCard
import app.signalio.ui.components.ExpressiveChip
import app.signalio.ui.components.HeroCard
import app.signalio.ui.components.LoadingSpinner
import app.signalio.ui.components.MenuAction
import app.signalio.ui.components.NetworkCard
import app.signalio.ui.components.NetworkDetailContent
import app.signalio.ui.components.NetworkDetailSheet
import app.signalio.ui.components.SearchField
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.components.ShareMenuButton
import app.signalio.ui.components.SortMenuButton
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalIsWide
import app.signalio.ui.theme.LocalUnits
import org.koin.compose.koinInject

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NetworksScreen(
    modifier: Modifier = Modifier,
    state: NetworksState = koinInject(),
    settings: AppSettings = koinInject(),
    repo: ScanRepository = koinInject(),
    insightEngine: InsightEngine = koinInject(),
    analyzer: app.signalio.domain.analysis.ChannelAnalyzer = koinInject(),
) {
    val t = LocalStrings.current
    val u = LocalUnits.current
    val wide = LocalIsWide.current
    val share = rememberShareActions()
    val list by state.networks.collectAsState()
    val all by state.allNetworks.collectAsState()
    val band by state.bandFilter.collectAsState()
    val favOnly by state.favoritesOnly.collectAsState()
    val query by state.query.collectAsState()
    val secF by state.security.collectAsState()
    val minR by state.minRssi.collectAsState()
    val sort by settings.networkSort.state.collectAsState()
    val favs by settings.favorites.state.collectAsState()
    val connected by state.connected.collectAsState()
    val conn by state.connection.collectAsState()
    val history by repo.history.collectAsState()
    val compact by settings.compactCards.state.collectAsState()
    val showVendor by settings.showVendor.state.collectAsState()
    val alertOn by settings.alertEnabled.state.collectAsState()
    val alertThr by settings.alertThreshold.state.collectAsState()
    val speedHist by settings.speedHistory.state.collectAsState()
    var open by remember { mutableStateOf<String?>(null) }

    if (all.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingSpinner() }
        return
    }
    val insights = remember(all, connected) { insightEngine.analyze(all, connected) }
    val connNetwork = conn?.let { c -> all.firstOrNull { it.bssid.equals(c.bssid, true) } }
    val sel = open?.let { b -> all.firstOrNull { it.bssid == b } }
    val sortLabels =
        listOf(
            NetworkSort.SIGNAL_DESC to t.sortSignalDesc,
            NetworkSort.SIGNAL_ASC to t.sortSignalAsc,
            NetworkSort.NAME to t.sortNameAsc,
            NetworkSort.CHANNEL to t.sortChannelAsc,
            NetworkSort.BAND to t.sortBandAsc,
        )

    val listUi: @Composable (Modifier) -> Unit = { m ->
        LazyColumn(
            m,
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            item(key = "connection") {
                ConnectionCard(
                    conn,
                    connNetwork,
                    onClick =
                        connNetwork?.let { n ->
                            { open = n.bssid }
                        },
                    modifier = Modifier.padding(bottom = 9.dp),
                )
            }
            val connRssi = conn?.rssi
            if (alertOn && connRssi != null && connRssi < alertThr) {
                item(key = "alert") {
                    Card(
                        Modifier.fillMaxWidth().padding(bottom = 9.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            ),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(t.alertBelow, style = MaterialTheme.typography.titleSmall)
                            Text("$connRssi dBm < $alertThr dBm", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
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
                                value =
                                    if (it.severity ==
                                        Severity.WARNING
                                    ) {
                                        t.warning
                                    } else {
                                        null
                                    },
                            )
                        },
                        Modifier.padding(bottom = 12.dp),
                    )
                }
            }
            // Sticky controls: always visible while scrolling the list.
            stickyHeader(key = "controls") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surface,
                        ).padding(top = 4.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SearchField(query, state::setQuery, t.searchNetworks, Modifier.weight(1f))
                        SortMenuButton(
                            sortLabels.map { (k, l) ->
                                MenuAction(l, selected = k == sort) { state.setSort(k) }
                            },
                        )
                        ShareMenuButton(
                            listOf(
                                MenuAction(t.shareText, Res.drawable.ic_share) {
                                    share.shareText("Signalio", networksText(list, t, repo.latest.value.timestampMs))
                                },
                                MenuAction(
                                    t.shareCsv,
                                    Res.drawable.ic_share,
                                ) { share.shareText("Signalio CSV", networksCsv(list)) },
                                MenuAction(t.saveCsv, Res.drawable.ic_download) {
                                    share.saveFile("signalio-networks.csv", "text/csv", networksCsv(list))
                                },
                                MenuAction(t.savePdf, Res.drawable.ic_download) {
                                    val now = repo.latest.value.timestampMs
                                    val pdf =
                                        buildPdf(
                                            reportLines(
                                                all,
                                                conn,
                                                analyzer,
                                                insights,
                                                speedHist.firstOrNull(),
                                                t,
                                                u,
                                                now,
                                            ),
                                        )
                                    share.saveFile("signalio-report.pdf", "application/pdf", pdf)
                                },
                                MenuAction(
                                    t.shareJson,
                                    Res.drawable.ic_share,
                                ) { share.shareText("Signalio JSON", networksJson(list)) },
                                MenuAction(t.saveJson, Res.drawable.ic_download) {
                                    share.saveFile("signalio-networks.json", "application/json", networksJson(list))
                                },
                            ),
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            ExpressiveChip(band == null && !favOnly && secF == null && minR == null, {
                                state.setBand(null)
                                state.setFavoritesOnly(false)
                                state.setSecurity(null)
                                state.setMinRssi(null)
                            }, t.all)
                        }
                        item { ExpressiveChip(favOnly, { state.setFavoritesOnly(!favOnly) }, t.favorites) }
                        items(listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6)) { b ->
                            ExpressiveChip(band == b, { state.setBand(if (band == b) null else b) }, b.label)
                        }
                        items(listOf("Open", "WEP", "WPA", "WPA2", "WPA3")) { sc ->
                            ExpressiveChip(secF == sc, { state.setSecurity(if (secF == sc) null else sc) }, sc)
                        }
                        items(listOf(-60, -70, -80)) { r ->
                            ExpressiveChip(minR == r, { state.setMinRssi(if (minR == r) null else r) }, "\u2265 $r dBm")
                        }
                    }
                }
            }
            if (list.isEmpty()) {
                item(key = "empty") {
                    Text(
                        if (query.isNotBlank()) t.noSearchResult else t.noMatch,
                        Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            itemsIndexed(list, key = { _, n -> n.bssid }) { i, n ->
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
                            n = sel,
                            all = all,
                            history = history,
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
                n = sel,
                all = all,
                history = history,
                favorite = favoriteKey(sel) in favs,
                connected = sel.bssid.equals(connected, true),
                onFavorite = { settings.toggleFavorite(sel) },
                onDismiss = { open = null },
                onSelectAp = { open = it.bssid },
            )
        }
    }
}
