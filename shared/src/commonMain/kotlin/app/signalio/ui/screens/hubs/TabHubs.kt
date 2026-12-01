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
package app.signalio.ui.screens.hubs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_history
import app.signalio.shared.res.ic_list
import app.signalio.shared.res.ic_show_chart
import app.signalio.shared.res.ic_sort
import app.signalio.shared.res.ic_speed
import app.signalio.ui.components.ExpressiveButtonGroup
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.screens.latency.LatencyScreen
import app.signalio.ui.screens.networks.CompareScreen
import app.signalio.ui.screens.networks.JournalScreen
import app.signalio.ui.screens.networks.NetworksScreen
import app.signalio.ui.screens.speedtest.SpeedtestScreen
import app.signalio.ui.theme.LocalIsWide
import app.signalio.ui.theme.LocalReduceMotion
import org.jetbrains.compose.resources.DrawableResource

private enum class NetworksView(
    val icon: DrawableResource,
) {
    List(Res.drawable.ic_list),
    Compare(Res.drawable.ic_sort),
    Journal(Res.drawable.ic_history),
}

private enum class SpeedView(
    val icon: DrawableResource,
) {
    Speed(Res.drawable.ic_speed),
    Latency(Res.drawable.ic_show_chart),
}

/** Networks tab: the live list, a before / after comparison and the connection log. */
@Composable
fun NetworksHubScreen(modifier: Modifier = Modifier) {
    val t = LocalStrings.current
    var view by remember { mutableStateOf(NetworksView.List) }
    Hub(
        modifier,
        NetworksView.entries,
        view,
        { view = it },
        { it.icon },
        {
            when (it) {
                NetworksView.List -> t.viewList
                NetworksView.Compare -> t.viewCompare
                NetworksView.Journal -> t.viewJournal
            }
        },
    ) { v ->
        when (v) {
            NetworksView.List -> NetworksScreen()
            NetworksView.Compare -> CompareScreen()
            NetworksView.Journal -> JournalScreen()
        }
    }
}

/** Speed tab: throughput test and continuous latency. */
@Composable
fun SpeedHubScreen(modifier: Modifier = Modifier) {
    val t = LocalStrings.current
    var view by remember { mutableStateOf(SpeedView.Speed) }
    Hub(
        modifier,
        SpeedView.entries,
        view,
        { view = it },
        { it.icon },
        {
            when (it) {
                SpeedView.Speed -> t.viewSpeed
                SpeedView.Latency -> t.viewLatency
            }
        },
    ) { v ->
        when (v) {
            SpeedView.Speed -> SpeedtestScreen()
            SpeedView.Latency -> LatencyScreen()
        }
    }
}

@Composable
private fun <T> Hub(
    modifier: Modifier,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    icon: (T) -> DrawableResource,
    label: (T) -> String,
    content: @Composable (T) -> Unit,
) {
    val reduce = LocalReduceMotion.current
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveButtonGroup(
            options = options,
            selected = selected,
            onSelect = onSelect,
            label = label,
            icon = icon,
            modifier = Modifier.padding(horizontal = 16.dp),
            scrollable = !LocalIsWide.current,
        )
        AnimatedContent(
            selected,
            Modifier.weight(1f),
            transitionSpec = {
                if (reduce) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    fadeIn() togetherWith
                        fadeOut()
                }
            },
            label = "hub",
        ) { v -> content(v) }
    }
}
