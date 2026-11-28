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
package app.signalio.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.signalio.ui.screens.channelgraph.ChannelgraphScreen
import app.signalio.ui.screens.channelrating.ChannelratingScreen
import app.signalio.ui.screens.networks.NetworksScreen
import app.signalio.ui.screens.settings.SettingsScreen
import app.signalio.ui.screens.timegraph.TimegraphScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignalioNav() {
    var tab by remember { mutableStateOf(Tab.Networks) }
    NavigationSuiteScaffold(
        navigationSuiteItems = {
            Tab.entries.forEach { t ->
                item(
                    selected = t == tab,
                    onClick = { tab = t },
                    icon = { Text(t.glyph) },
                    label = { Text(t.label) },
                )
            }
        },
    ) {
        Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Signalio - " + tab.label) }) }) { pad ->
            val m = Modifier.padding(pad)
            when (tab) {
                Tab.Networks -> NetworksScreen(m)
                Tab.Channels -> ChannelgraphScreen(m)
                Tab.Rating -> ChannelratingScreen(m)
                Tab.Time -> TimegraphScreen(m)
                Tab.Settings -> SettingsScreen(m)
            }
        }
    }
}
