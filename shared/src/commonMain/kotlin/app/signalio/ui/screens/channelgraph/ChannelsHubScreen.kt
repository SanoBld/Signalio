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
import app.signalio.data.prefs.AppSettings
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_description
import app.signalio.shared.res.ic_insert_chart
import app.signalio.shared.res.ic_list
import app.signalio.shared.res.ic_location_on
import app.signalio.shared.res.ic_show_chart
import app.signalio.ui.components.BandFilterRow
import app.signalio.ui.components.ExpressiveButtonGroup
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.screens.channelrating.ChannelratingScreen
import app.signalio.ui.screens.timegraph.TimegraphScreen
import app.signalio.ui.theme.LocalReduceMotion
import org.jetbrains.compose.resources.DrawableResource
import org.koin.compose.koinInject

private enum class ChannelView(
    val icon: DrawableResource,
) {
    Graph(Res.drawable.ic_insert_chart),
    Rating(Res.drawable.ic_list),
    Time(Res.drawable.ic_show_chart),
    Table(Res.drawable.ic_description),
    Available(Res.drawable.ic_location_on),
}

@Composable
fun ChannelsHubScreen(
    modifier: Modifier = Modifier,
    prefs: AppSettings = koinInject(),
) {
    var view by remember { mutableStateOf(ChannelView.Graph) }
    var band by remember { mutableStateOf(prefs.defaultBand.value) }
    val reduce = LocalReduceMotion.current
    val t = LocalStrings.current
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ExpressiveButtonGroup(
            options = ChannelView.entries,
            selected = view,
            onSelect = { view = it },
            label = {
                when (it) {
                    ChannelView.Graph -> t.viewGraph
                    ChannelView.Rating -> t.viewRating
                    ChannelView.Time -> t.viewTime
                    ChannelView.Table -> t.viewTable
                    ChannelView.Available -> t.viewAvailable
                }
            },
            icon = { it.icon },
            modifier = Modifier.padding(horizontal = 16.dp),
            scrollable = !app.signalio.ui.theme.LocalIsWide.current,
        )
        if (view == ChannelView.Graph ||
            view == ChannelView.Rating
        ) {
            BandFilterRow(band, Modifier.padding(horizontal = 16.dp)) { band = it }
        }
        AnimatedContent(
            view,
            Modifier.weight(1f),
            transitionSpec = {
                if (reduce) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    fadeIn() togetherWith
                        fadeOut()
                }
            },
            label = "channels",
        ) { v ->
            when (v) {
                ChannelView.Graph -> ChannelgraphScreen(band)
                ChannelView.Rating -> ChannelratingScreen(band)
                ChannelView.Time -> TimegraphScreen()
                ChannelView.Table -> NetworkTableScreen()
                ChannelView.Available -> ChannelAvailableScreen()
            }
        }
    }
}
