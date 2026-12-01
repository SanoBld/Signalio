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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.signalio.core.update.UpdateState
import app.signalio.ui.components.ExpressiveShapes
import app.signalio.ui.components.SIcon
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.screens.channelgraph.ChannelsHubScreen
import app.signalio.ui.screens.heatmap.HeatmapScreen
import app.signalio.ui.screens.hubs.NetworksHubScreen
import app.signalio.ui.screens.hubs.SpeedHubScreen
import app.signalio.ui.screens.settings.SettingsScreen
import app.signalio.ui.screens.updates.UpdateBanner
import app.signalio.ui.theme.LocalIsWide
import app.signalio.ui.theme.LocalReduceMotion
import app.signalio.ui.theme.fastSpatial
import org.koin.compose.koinInject

private fun maxContentWidth(t: Tab): Dp =
    when (t) {
        Tab.Networks -> 1360.dp
        Tab.Channels, Tab.Heatmap, Tab.Speed -> 1120.dp
        Tab.Settings -> 760.dp
    }

/** Width from which the tabs move from a bottom bar to a side rail. */
private val RailBreakpoint = 600.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignalioNav() {
    val strings = LocalStrings.current
    var tab by remember { mutableStateOf(Tab.Networks) }
    val updates: UpdateState = koinInject()
    val announced by updates.announced.collectAsState()
    val hasUpdate by updates.hasUpdate.collectAsState()
    var openUpdates by remember { mutableStateOf(false) }
    val reduce = LocalReduceMotion.current
    BoxWithConstraints(
        Modifier.fillMaxSize().onPreviewKeyEvent { e ->
            // Desktop shortcuts: Ctrl+1..5 jumps to a tab, Ctrl+Tab / Ctrl+Shift+Tab cycles.
            if (e.type != KeyEventType.KeyDown || !e.isCtrlPressed) return@onPreviewKeyEvent false
            val tabs = Tab.entries
            val digit = listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five).indexOf(e.key)
            when {
                digit in tabs.indices -> {
                    tab = tabs[digit]
                    true
                }
                e.key == Key.Tab -> {
                    tab =
                        tabs[(tabs.indexOf(tab) + if (e.isShiftPressed) tabs.size - 1 else 1) % tabs.size]
                    true
                }
                else -> false
            }
        },
    ) {
        val useRail = maxWidth >= RailBreakpoint
        // Short landscape phones: drop the big header to give the content the height.
        val shortHeight = maxHeight < 480.dp
        Row(Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    // Tab buttons are centered vertically; they scroll if the window is very short.
                    // Never use fillMaxWidth here: the rail has unbounded max width inside a Row,
                    // so it would take the whole window and push the content off-screen.
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Column(
                            Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Tab.entries.forEach { t ->
                                NavigationRailItem(
                                    selected = t == tab,
                                    onClick = { tab = t },
                                    icon = { NavIcon(t, t == tab, badge = hasUpdate && t == Tab.Settings) },
                                    label = { Text(strings.tab(t)) },
                                    alwaysShowLabel = true,
                                )
                            }
                        }
                    }
                }
            }
            Scaffold(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                topBar = { if (!shortHeight) AppHeader(tab) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar {
                            Tab.entries.forEach { t ->
                                NavigationBarItem(
                                    selected = t == tab,
                                    onClick = { tab = t },
                                    icon = { NavIcon(t, t == tab, badge = hasUpdate && t == Tab.Settings) },
                                    label = { Text(strings.tab(t)) },
                                )
                            }
                        }
                    }
                },
            ) { pad ->
                Column(Modifier.padding(pad).fillMaxSize()) {
                    // In-app update notification, above every tab until dismissed.
                    // Keeps the last release so the banner keeps its content while it animates out.
                    val lastAnnounced = remember { arrayOfNulls<app.signalio.core.update.ReleaseInfo>(1) }
                    if (announced != null) lastAnnounced[0] = announced
                    val bannerRelease = announced ?: lastAnnounced[0]
                    AnimatedVisibility(announced != null && tab != Tab.Settings) {
                        bannerRelease?.let { r ->
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                                UpdateBanner(
                                    r,
                                    updates,
                                    onDetails = {
                                        tab = Tab.Settings
                                        openUpdates = true
                                    },
                                    modifier =
                                        Modifier
                                            .widthIn(
                                                max = 760.dp,
                                            ).padding(horizontal = 16.dp)
                                            .padding(bottom = 8.dp),
                                )
                            }
                        }
                    }
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                        val wide = maxWidth >= 840.dp
                        CompositionLocalProvider(LocalIsWide provides wide) {
                            AnimatedContent(
                                targetState = tab,
                                transitionSpec = {
                                    if (reduce) {
                                        EnterTransition.None togetherWith ExitTransition.None
                                    } else {
                                        (
                                            fadeIn(tween(260, delayMillis = 50)) +
                                                slideInVertically(tween(300)) { it / 18 }
                                        ) togetherWith
                                            fadeOut(tween(110))
                                    }
                                },
                                label = "tab",
                                // Avoid animating the container size while screens swap.
                                contentAlignment = Alignment.TopCenter,
                            ) { t ->
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                                    Box(Modifier.widthIn(max = maxContentWidth(t)).fillMaxSize()) {
                                        when (t) {
                                            Tab.Networks -> NetworksHubScreen()
                                            Tab.Channels -> ChannelsHubScreen()
                                            Tab.Heatmap -> HeatmapScreen()
                                            Tab.Speed -> SpeedHubScreen()
                                            Tab.Settings ->
                                                SettingsScreen(openUpdates = openUpdates, onUpdatesOpened = {
                                                    openUpdates =
                                                        false
                                                })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Tab icon that pops with a spring when it becomes selected. */
@Composable
private fun NavIcon(
    t: Tab,
    selected: Boolean,
    badge: Boolean = false,
) {
    val scale by animateFloatAsState(
        if (selected) 1.18f else 1f,
        fastSpatial(),
        label = "navIcon",
    )
    BadgedBox(badge = { if (badge) Badge() }) {
        SIcon(
            t.icon,
            modifier =
                Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
        )
    }
}

/** Compact, original header: tonal cookie badge with the tab icon, small brand label and a bold title. */
@Composable
private fun AppHeader(tab: Tab) {
    val cs = MaterialTheme.colorScheme
    val t = LocalStrings.current
    androidx.compose.foundation.layout.Row(
        Modifier
            .fillMaxWidth()
            .background(cs.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Start,
    ) {
        Box(
            Modifier.size(44.dp).clip(ExpressiveShapes.cookie9).background(cs.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            SIcon(tab.icon, tint = cs.onPrimaryContainer, size = 24.dp)
        }
        androidx.compose.foundation.layout
            .Spacer(Modifier.size(14.dp))
        androidx.compose.foundation.layout.Column {
            Text(
                t.tab(tab),
                style =
                    MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                    ),
                maxLines = 1,
            )
        }
    }
}
