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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.screens.channelrating.ChannelratingScreen
import app.signalio.ui.screens.timegraph.TimegraphScreen

private enum class ChannelView(val label: String) { Graph("Graph"), Rating("Rating"), Time("Time") }

@Composable
fun ChannelsHubScreen(modifier: Modifier = Modifier) {
    var view by remember { mutableStateOf(ChannelView.Graph) }
    val t = LocalStrings.current
    Column(modifier.fillMaxSize(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            ChannelView.entries.forEachIndexed { i, v ->
                SegmentedButton(
                    selected = view == v,
                    onClick = { view = v },
                    shape = SegmentedButtonDefaults.itemShape(i, ChannelView.entries.size),
                ) {
                    Text(
                        when (v) {
                            ChannelView.Graph -> t.viewGraph
                            ChannelView.Rating -> t.viewRating
                            ChannelView.Time -> t.viewTime
                        },
                    )
                }
            }
        }
        AnimatedContent(view, Modifier.weight(1f), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "channels") { v ->
            when (v) {
                ChannelView.Graph -> ChannelgraphScreen()
                ChannelView.Rating -> ChannelratingScreen()
                ChannelView.Time -> TimegraphScreen()
            }
        }
    }
}
