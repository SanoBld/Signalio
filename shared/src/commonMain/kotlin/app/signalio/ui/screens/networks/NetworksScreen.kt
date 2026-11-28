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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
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
import app.signalio.ui.components.HeroCard
import app.signalio.ui.components.NetworkCard
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyRow

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NetworksScreen(modifier: Modifier = Modifier, state: NetworksState = koinInject()) {
    val list by state.networks.collectAsState()
    val band by state.bandFilter.collectAsState()
    if (list.isEmpty() && band == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { ContainedLoadingIndicator() }
        return
    }
    LazyColumn(
        modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        item(key = "hero") { HeroCard(list, Modifier.padding(bottom = 9.dp)) }
        item(key = "filters") {
            LazyRow(Modifier.padding(bottom = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(band == null, { state.setBand(null) }, { Text("All") }) }
                items(listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6)) { b ->
                    FilterChip(band == b, { state.setBand(b) }, { Text(b.label) })
                }
            }
        }
        itemsIndexed(list, key = { _, n -> n.bssid }) { i, n ->
            var shown by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(i.coerceAtMost(8) * 45L)
                shown = true
            }
            AnimatedVisibility(shown, Modifier.animateItem(), enter = fadeIn() + slideInVertically { it / 5 }) {
                NetworkCard(n, first = i == 0, last = i == list.lastIndex)
            }
        }
    }
}
