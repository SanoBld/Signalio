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
package app.signalio.ui.screens.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiBand
import app.signalio.core.update.UpdateState
import app.signalio.core.util.APP_VERSION
import app.signalio.data.map.MapStyle
import app.signalio.data.prefs.Accent
import app.signalio.data.prefs.AppLanguage
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.DistanceUnit
import app.signalio.data.prefs.FontOption
import app.signalio.data.prefs.SignalUnit
import app.signalio.data.prefs.SpeedUnit
import app.signalio.data.prefs.ThemeMode
import app.signalio.data.prefs.ThemePaletteStyle
import app.signalio.data.speedtest.SpeedServers
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_arrow_back
import app.signalio.shared.res.ic_brightness_low
import app.signalio.shared.res.ic_check
import app.signalio.shared.res.ic_color_lens
import app.signalio.shared.res.ic_description
import app.signalio.shared.res.ic_devices
import app.signalio.shared.res.ic_download
import app.signalio.shared.res.ic_fast_forward
import app.signalio.shared.res.ic_filter_list
import app.signalio.shared.res.ic_group
import app.signalio.shared.res.ic_history
import app.signalio.shared.res.ic_info_outline
import app.signalio.shared.res.ic_insert_chart
import app.signalio.shared.res.ic_language
import app.signalio.shared.res.ic_location_on
import app.signalio.shared.res.ic_map
import app.signalio.shared.res.ic_network_wifi
import app.signalio.shared.res.ic_palette
import app.signalio.shared.res.ic_pause
import app.signalio.shared.res.ic_reset
import app.signalio.shared.res.ic_show_chart
import app.signalio.shared.res.ic_signal_wifi_2_bar
import app.signalio.shared.res.ic_speed
import app.signalio.shared.res.ic_star
import app.signalio.shared.res.ic_upload
import app.signalio.ui.components.ExpressiveButtonGroup
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.ExpressiveChip
import app.signalio.ui.components.ExpressiveShapes
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.SIcon
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.navigation.PlatformBackHandler
import app.signalio.ui.screens.speedtest.SpeedServerPicker
import app.signalio.ui.screens.updates.UpdatesPage
import app.signalio.ui.theme.LocalReduceMotion
import app.signalio.ui.theme.defaultEffects
import app.signalio.ui.theme.defaultSpatial
import app.signalio.ui.theme.fastSpatial
import app.signalio.ui.theme.toKolor
import com.materialkolor.material3.dynamicColorScheme
import org.koin.compose.koinInject

private enum class Dlg { Server, ClearFavorites, ClearSpeed, Reset, Country, ImportOk, ImportFail }

/** Settings pages. [rank] drives the slide direction: deeper pages slide in from the right. */
private enum class Page(
    val rank: Int,
) {
    Appearance(1),
    Units(1),
    Scanning(1),
    Speed(1),
    Data(1),
    Device(1),
    Updates(1),
    About(1),
    Licenses(2),
}

/**
 * @param openUpdates set by the update banner: opens Settings › Updates, then [onUpdatesOpened] is called.
 */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    s: AppSettings = koinInject(),
    updates: UpdateState = koinInject(),
    openUpdates: Boolean = false,
    onUpdatesOpened: () -> Unit = {},
) {
    val t = LocalStrings.current
    var page by remember { mutableStateOf<Page?>(if (openUpdates) Page.Updates else null) }
    LaunchedEffect(openUpdates) {
        if (openUpdates) {
            page = Page.Updates
            onUpdatesOpened()
        }
    }
    val hasUpdate by updates.hasUpdate.collectAsState()
    var dlg by remember { mutableStateOf<Dlg?>(null) }
    val favs by s.favorites.state.collectAsState()
    val serverId by s.speedServer.state.collectAsState()
    val speedHist by s.speedHistory.state.collectAsState()
    var importedCount by remember { mutableStateOf(0) }

    PlatformBackHandler(enabled = page != null) { page = if (page == Page.Licenses) Page.About else null }

    val reduceMotion = LocalReduceMotion.current
    val slide = defaultSpatial<IntOffset>()
    val fade = defaultEffects<Float>()
    AnimatedContent(
        targetState = page,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            if (reduceMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                val forward = (targetState?.rank ?: 0) > (initialState?.rank ?: 0)
                val dir = if (forward) 1 else -1
                (slideInHorizontally(slide) { dir * it / 4 } + fadeIn(fade)) togetherWith
                    (slideOutHorizontally(slide) { -dir * it / 4 } + fadeOut(fade))
            }
        },
        label = "settingsPage",
    ) { p ->
        when (p) {
            null -> SettingsHub(hasUpdate, onOpen = { page = it })
            Page.Appearance -> PageScaffold(t.secAppearance, { page = null }) { AppearancePage(s) }
            Page.Units -> PageScaffold(t.secUnits, { page = null }) { UnitsPage(s) }
            Page.Scanning -> PageScaffold(t.secScanning, { page = null }) { ScanningPage(s) { dlg = Dlg.Country } }
            Page.Speed -> PageScaffold(t.secSpeed, { page = null }) { SpeedPage(s, serverId) { dlg = Dlg.Server } }
            Page.Data ->
                PageScaffold(t.secData, { page = null }) {
                    DataPage(
                        s,
                        favs.size,
                        speedHist.size,
                        onClearFavs = { dlg = Dlg.ClearFavorites },
                        onClearSpeed = { dlg = Dlg.ClearSpeed },
                        onImported = { n ->
                            importedCount = n
                            dlg = if (n >= 0) Dlg.ImportOk else Dlg.ImportFail
                        },
                    )
                }
            Page.Device -> PageScaffold(t.secDevice, { page = null }) { DevicePage() }
            Page.Updates -> PageScaffold(t.secUpdates, { page = null }) { UpdatesPage(updates, s) }
            Page.About ->
                PageScaffold(t.secAbout, { page = null }) {
                    AboutPage(onLicenses = { page = Page.Licenses }, onReset = { dlg = Dlg.Reset })
                }
            Page.Licenses -> PageScaffold(t.licensesTitle, { page = Page.About }) { LicensesContent() }
        }
    }

    when (dlg) {
        Dlg.Server -> SpeedServerPicker(s) { dlg = null }
        Dlg.Country ->
            app.signalio.ui.screens.channelgraph.CountryPickerDialog(s.countryCode.value, {
                s.countryCode.value =
                    it
            }) { dlg = null }
        Dlg.ClearFavorites ->
            AlertDialog(
                onDismissRequest = { dlg = null },
                title = { Text(t.clearFavTitle) },
                text = { Text(t.clearFavBody) },
                confirmButton = {
                    ExpressiveTextButton({
                        s.favorites.value = emptySet()
                        dlg = null
                    }) { Text(t.clearAction) }
                },
                dismissButton = { ExpressiveTextButton({ dlg = null }) { Text(t.cancel) } },
            )
        Dlg.ClearSpeed ->
            AlertDialog(
                onDismissRequest = { dlg = null },
                title = { Text(t.clearSpeedTitle) },
                text = { Text(t.clearSpeedBody) },
                confirmButton = {
                    ExpressiveTextButton({
                        s.speedHistory.value = emptyList()
                        dlg = null
                    }) { Text(t.clearAction) }
                },
                dismissButton = { ExpressiveTextButton({ dlg = null }) { Text(t.cancel) } },
            )
        Dlg.ImportOk ->
            AlertDialog(
                onDismissRequest = { dlg = null },
                title = { Text(t.importDoneTitle) },
                text = { Text(t.importDoneBody(importedCount)) },
                confirmButton = { ExpressiveTextButton({ dlg = null }) { Text(t.close) } },
            )
        Dlg.ImportFail ->
            AlertDialog(
                onDismissRequest = { dlg = null },
                title = { Text(t.importFailTitle) },
                text = { Text(t.importFailBody) },
                confirmButton = { ExpressiveTextButton({ dlg = null }) { Text(t.close) } },
            )
        Dlg.Reset ->
            AlertDialog(
                onDismissRequest = { dlg = null },
                title = { Text(t.resetTitle) },
                text = { Text(t.resetBody) },
                confirmButton = {
                    ExpressiveTextButton({
                        s.resetAll()
                        dlg = null
                    }) { Text(t.resetAction) }
                },
                dismissButton = { ExpressiveTextButton({ dlg = null }) { Text(t.cancel) } },
            )
        null -> Unit
    }
}

@Composable
private fun PageScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val t = LocalStrings.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState(),
            ).padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            androidx.compose.material3.IconButton(onBack, shapes = IconButtonDefaults.shapes()) {
                androidx.compose.material3.Icon(
                    org.jetbrains.compose.resources
                        .painterResource(Res.drawable.ic_arrow_back),
                    contentDescription = t.back,
                )
            }
            Text(title, style = MaterialTheme.typography.headlineSmall)
        }
        content()
    }
}

// ---------------------------------------------------------------- hub

@Composable
private fun SettingsHub(
    hasUpdate: Boolean,
    onOpen: (Page) -> Unit,
) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState(),
            ).padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        ExpressiveCard(
            Modifier.padding(0.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor = cs.primaryContainer,
                    contentColor = cs.onPrimaryContainer,
                ),
        ) {
            Row(
                Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    Modifier.size(64.dp).clip(ExpressiveShapes.cookie12).background(cs.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    SIcon(Res.drawable.ic_network_wifi, tint = cs.onPrimary, size = 32.dp)
                }
                Column {
                    Text("Signalio", style = MaterialTheme.typography.headlineSmall)
                    Text(t.tagline, style = MaterialTheme.typography.bodyMedium)
                    Text("v$APP_VERSION", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        SettingsGroup(
            "",
            listOf(
                SettingRow(t.secAppearance, t.catAppearanceDesc, Res.drawable.ic_palette, onClick = {
                    onOpen(Page.Appearance)
                }, chevron = true),
                SettingRow(
                    t.secUnits,
                    t.catUnitsDesc,
                    Res.drawable.ic_location_on,
                    onClick = { onOpen(Page.Units) },
                    chevron = true,
                ),
                SettingRow(t.secScanning, t.catScanningDesc, Res.drawable.ic_network_wifi, onClick = {
                    onOpen(Page.Scanning)
                }, chevron = true),
                SettingRow(
                    t.secSpeed,
                    t.catSpeedDesc,
                    Res.drawable.ic_speed,
                    onClick = { onOpen(Page.Speed) },
                    chevron = true,
                ),
                SettingRow(
                    t.secData,
                    t.catDataDesc,
                    Res.drawable.ic_star,
                    onClick = { onOpen(Page.Data) },
                    chevron = true,
                ),
                SettingRow(
                    t.secDevice,
                    t.catDeviceDesc,
                    Res.drawable.ic_devices,
                    onClick = { onOpen(Page.Device) },
                    chevron = true,
                ),
                SettingRow(
                    t.secUpdates,
                    t.catUpdatesDesc,
                    Res.drawable.ic_download,
                    value = if (hasUpdate) "●" else null,
                    onClick = { onOpen(Page.Updates) },
                    chevron = true,
                ),
                SettingRow(
                    t.secAbout,
                    t.catAboutDesc,
                    Res.drawable.ic_info_outline,
                    onClick = { onOpen(Page.About) },
                    chevron = true,
                ),
            ),
        )
    }
}

// ---------------------------------------------------------------- pages

@Composable
private fun <T> ChipChoice(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o -> ExpressiveChip(o == selected, { onSelect(o) }, label(o)) }
    }
}

@Composable
private fun AppearancePage(s: AppSettings) {
    val t = LocalStrings.current
    val lang by s.language.state.collectAsState()
    val theme by s.themeMode.state.collectAsState()
    val style by s.themeStyle.state.collectAsState()
    val font by s.font.state.collectAsState()
    val dynamic by s.dynamicColor.state.collectAsState()
    val black by s.pureBlack.state.collectAsState()
    val accent by s.accent.state.collectAsState()
    val reduce by s.reduceMotion.state.collectAsState()
    val compact by s.compactCards.state.collectAsState()

    PreviewCard()
    SettingsGroup(
        t.secColors,
        listOf(
            SettingRow(t.theme, t.themeDesc, Res.drawable.ic_brightness_low, bottom = {
                ExpressiveButtonGroup(ThemeMode.entries, theme, { s.themeMode.value = it }, { t.themeModeLabel(it) })
            }),
            SettingRow(
                t.dynamicColor,
                t.dynamicColorDesc,
                Res.drawable.ic_color_lens,
                info = t.infoDynamicColor,
                onClick = { s.dynamicColor.value = !dynamic },
                trailing = { Switch(dynamic, { s.dynamicColor.value = it }) },
            ),
            SettingRow(t.paletteStyle, t.paletteStyleDesc, Res.drawable.ic_palette, bottom = {
                ChipChoice(ThemePaletteStyle.entries, style, { t.paletteLabel(it) }) { s.themeStyle.value = it }
            }),
            SettingRow(t.accentColor, t.accentDesc, Res.drawable.ic_color_lens, bottom = {
                AccentPicker(accent, style) {
                    s.accent.value =
                        it
                }
            }),
            SettingRow(
                t.pureBlack,
                t.pureBlackDesc,
                Res.drawable.ic_brightness_low,
                onClick = { s.pureBlack.value = !black },
                trailing = { Switch(black, { s.pureBlack.value = it }) },
            ),
        ),
    )
    SettingsGroup(
        t.secLook,
        listOf(
            SettingRow(t.font, t.fontDesc, Res.drawable.ic_language, bottom = {
                ChipChoice(FontOption.entries, font, { t.fontLabel(it) }) { s.font.value = it }
            }),
            SettingRow(t.language, t.languageDesc, Res.drawable.ic_language, bottom = {
                // Eight options do not fit in a button group: wrap them as chips instead.
                ChipChoice(AppLanguage.entries, lang, { t.languageLabel(it) }) { s.language.value = it }
            }),
            SettingRow(
                t.reduceMotion,
                t.reduceMotionDesc,
                Res.drawable.ic_fast_forward,
                onClick = { s.reduceMotion.value = !reduce },
                trailing = { Switch(reduce, { s.reduceMotion.value = it }) },
            ),
            SettingRow(
                t.compactCards,
                t.compactCardsDesc,
                Res.drawable.ic_filter_list,
                onClick = { s.compactCards.value = !compact },
                trailing = { Switch(compact, { s.compactCards.value = it }) },
            ),
        ),
    )
}

@Composable
private fun PreviewCard() {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    ExpressiveCard(colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh)) {
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(52.dp).clip(ExpressiveShapes.cookie9).background(cs.primary))
            Box(Modifier.size(40.dp).clip(ExpressiveShapes.burst).background(cs.tertiary))
            Box(Modifier.size(32.dp).clip(CircleShape).background(cs.secondary))
            Column(Modifier.padding(start = 6.dp)) {
                Text(t.previewTitle, style = MaterialTheme.typography.titleMedium)
                Text(t.previewBody, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun UnitsPage(s: AppSettings) {
    val t = LocalStrings.current
    val signal by s.signalUnit.state.collectAsState()
    val dist by s.distanceUnit.state.collectAsState()
    val speed by s.speedUnit.state.collectAsState()
    SettingsGroup(
        t.secUnits,
        listOf(
            SettingRow(t.signalUnit, null, Res.drawable.ic_network_wifi, bottom = {
                ExpressiveButtonGroup(
                    SignalUnit.entries,
                    signal,
                    { s.signalUnit.value = it },
                    { t.signalUnitLabel(it) },
                )
            }),
            SettingRow(t.distanceUnit, t.distanceDesc, Res.drawable.ic_location_on, bottom = {
                ExpressiveButtonGroup(
                    DistanceUnit.entries,
                    dist,
                    { s.distanceUnit.value = it },
                    { t.distanceUnitLabel(it) },
                )
            }),
            SettingRow(t.speedUnit, null, Res.drawable.ic_fast_forward, bottom = {
                ExpressiveButtonGroup(SpeedUnit.entries, speed, { s.speedUnit.value = it }, {
                    if (it ==
                        SpeedUnit.MBPS
                    ) {
                        "Mbps"
                    } else {
                        "MB/s"
                    }
                })
            }),
        ),
    )
}

@Composable
private fun ScanningPage(
    s: AppSettings,
    onCountry: () -> Unit,
) {
    val t = LocalStrings.current
    val interval by s.scanIntervalSec.state.collectAsState()
    val pauseBg by s.pauseInBackground.state.collectAsState()
    val hidden by s.showHidden.state.collectAsState()
    val history by s.historySize.state.collectAsState()
    val band by s.defaultBand.state.collectAsState()
    val vendor by s.showVendor.state.collectAsState()
    val map by s.mapStyle.state.collectAsState()
    val alertOn by s.alertEnabled.state.collectAsState()
    val alertThr by s.alertThreshold.state.collectAsState()
    val country by s.countryCode.state.collectAsState()
    SettingsGroup(
        t.secScanning,
        listOf(
            SettingRow(
                t.scanInterval,
                if (interval <=
                    1
                ) {
                    t.refreshHeavy
                } else {
                    t.scanIntervalDesc
                },
                Res.drawable.ic_reset,
                t.refreshValue(interval),
                info = t.infoRefresh,
                bottom = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChipChoice(listOf(0, 1, 2, 4, 10, 30, 60, 300), interval, { t.refreshValue(it) }) {
                            s.scanIntervalSec.value =
                                it
                        }
                        Slider(
                            interval.coerceAtMost(60).toFloat(),
                            { s.scanIntervalSec.value = it.toInt() },
                            valueRange =
                                0f..60f,
                            steps = 59,
                        )
                    }
                },
            ),
            SettingRow(
                t.pauseBackground,
                t.pauseBackgroundDesc,
                Res.drawable.ic_pause,
                info = t.infoPauseBg,
                onClick = { s.pauseInBackground.value = !pauseBg },
                trailing = { Switch(pauseBg, { s.pauseInBackground.value = it }) },
            ),
            SettingRow(
                t.showHidden,
                t.showHiddenDesc,
                Res.drawable.ic_filter_list,
                onClick = { s.showHidden.value = !hidden },
                trailing = { Switch(hidden, { s.showHidden.value = it }) },
            ),
            SettingRow(
                t.showVendor,
                t.showVendorDesc,
                Res.drawable.ic_group,
                onClick = { s.showVendor.value = !vendor },
                trailing = { Switch(vendor, { s.showVendor.value = it }) },
            ),
            SettingRow(
                t.alertsTitle,
                t.alertsDesc,
                Res.drawable.ic_info_outline,
                onClick = { s.alertEnabled.value = !alertOn },
                trailing = { Switch(alertOn, { s.alertEnabled.value = it }) },
            ),
            SettingRow(
                t.alertThreshold,
                null,
                Res.drawable.ic_signal_wifi_2_bar,
                "$alertThr dBm",
                info = t.infoAlertThreshold,
                bottom = {
                    Slider(
                        alertThr.toFloat(),
                        { s.alertThreshold.value = it.toInt() },
                        valueRange = -90f..-50f,
                    )
                },
            ),
            SettingRow(t.historyLength, t.historyLengthDesc, Res.drawable.ic_show_chart, info = t.infoHistory, bottom = {
                ChipChoice(listOf(60, 120, 300, 600), history, { t.samples(it) }) { s.historySize.value = it }
            }),
            SettingRow(
                t.countryTitle,
                t.countryDesc,
                Res.drawable.ic_location_on,
                country,
                onCountry,
                chevron = true,
                info = t.infoCountry,
            ),
            SettingRow(t.defaultBand, t.defaultBandDesc, Res.drawable.ic_insert_chart, info = t.infoDefaultBand, bottom = {
                ExpressiveButtonGroup(listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6), band, {
                    s.defaultBand.value =
                        it
                }, { it.label })
            }),
            SettingRow(t.defaultMap, t.defaultMapDesc, Res.drawable.ic_map, bottom = {
                ExpressiveButtonGroup(
                    MapStyle.entries,
                    map,
                    { s.mapStyle.value = it },
                    {
                        when (it) {
                            MapStyle.OFF -> t.mapOff
                            MapStyle.PLAN -> t.mapPlan
                            MapStyle.SATELLITE -> t.mapSatellite
                        }
                    },
                )
            }),
        ),
    )
}

@Composable
private fun SpeedPage(
    s: AppSettings,
    serverId: String,
    onServer: () -> Unit,
) {
    val t = LocalStrings.current
    val duration by s.speedDuration.state.collectAsState()
    val save by s.saveSpeedHistory.state.collectAsState()
    SettingsGroup(
        t.secSpeed,
        listOf(
            SettingRow(
                t.testServer,
                t.testServerDesc,
                Res.drawable.ic_network_wifi,
                SpeedServers.all.firstOrNull { it.id == serverId }?.name ?: "Cloudflare",
                onServer,
                chevron = true,
            ),
            SettingRow(t.testDuration, t.testDurationDesc, Res.drawable.ic_speed, bottom = {
                ChipChoice(listOf(5, 8, 15, 30), duration, { t.seconds(it) }) { s.speedDuration.value = it }
            }),
            SettingRow(
                t.saveSpeedHistory,
                t.saveSpeedHistoryDesc,
                Res.drawable.ic_description,
                onClick = { s.saveSpeedHistory.value = !save },
                trailing = { Switch(save, { s.saveSpeedHistory.value = it }) },
            ),
        ),
    )
}

@Composable
private fun DataPage(
    s: AppSettings,
    favCount: Int,
    speedCount: Int,
    onClearFavs: () -> Unit,
    onClearSpeed: () -> Unit,
    onImported: (Int) -> Unit,
) {
    val t = LocalStrings.current
    val share =
        app.signalio.core.share
            .rememberShareActions()
    var withHistory by remember { mutableStateOf(true) }
    SettingsGroup(
        t.backupTitle,
        listOf(
            SettingRow(
                t.exportBackup,
                t.exportBackupDesc,
                Res.drawable.ic_download,
                onClick = { share.saveFile("signalio-backup.json", "application/json", s.exportBackup(withHistory)) },
            ),
            SettingRow(
                t.importBackup,
                t.importBackupDesc,
                Res.drawable.ic_upload,
                onClick = { share.pickFile { txt -> if (txt != null) onImported(s.importBackup(txt)) } },
            ),
            SettingRow(
                t.includeHistory,
                t.includeHistoryDesc,
                Res.drawable.ic_history,
                onClick = { withHistory = !withHistory },
                trailing = { Switch(withHistory, { withHistory = it }) },
            ),
        ),
    )
    SettingsGroup(
        t.secData,
        listOf(
            SettingRow(
                t.favoriteNetworks,
                t.savedCount(favCount),
                Res.drawable.ic_star,
                onClick = if (favCount == 0) null else onClearFavs,
                value = if (favCount == 0) null else t.clearAction,
            ),
            SettingRow(
                t.clearSpeedHistory,
                t.savedCount(speedCount),
                Res.drawable.ic_speed,
                onClick = if (speedCount == 0) null else onClearSpeed,
                value = if (speedCount == 0) null else t.clearAction,
            ),
        ),
    )
}

@Composable
private fun AboutPage(
    onLicenses: () -> Unit,
    onReset: () -> Unit,
) {
    val t = LocalStrings.current
    SettingsGroup(
        t.secAbout,
        listOf(
            SettingRow("Signalio", t.tagline, Res.drawable.ic_info_outline, APP_VERSION),
            SettingRow(
                t.licensesTitle,
                t.licensesDesc,
                Res.drawable.ic_description,
                onClick = onLicenses,
                chevron = true,
            ),
            SettingRow(t.license, t.licenseDesc, Res.drawable.ic_language),
            SettingRow(t.credits, t.creditsDesc, Res.drawable.ic_group),
            SettingRow(t.resetSettings, t.resetSettingsDesc, Res.drawable.ic_reset, onClick = onReset),
        ),
    )
}

// ---------------------------------------------------------------- accent picker

@Composable
private fun AccentPicker(
    selected: Accent,
    style: ThemePaletteStyle,
    onSelect: (Accent) -> Unit,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding =
            androidx.compose.foundation.layout
                .PaddingValues(vertical = 4.dp),
    ) {
        items(Accent.entries) { a ->
            val on = a == selected
            val scale by animateFloatAsState(
                if (on) 1.12f else 1f,
                fastSpatial(),
                label = "accentScale",
            )
            val scheme =
                remember(
                    a,
                    style,
                    dark,
                ) { dynamicColorScheme(seedColor = Color(a.argb), isDark = dark, style = style.toKolor()) }
            // The selected swatch turns into a cookie, the others stay round.
            val shape = if (on) ExpressiveShapes.cookie9 else CircleShape
            Box(
                Modifier
                    .size(52.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }.clip(shape)
                    .clickable { onSelect(a) },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(scheme.primary, Offset.Zero, Size(size.width / 2f, size.height))
                    drawRect(scheme.tertiary, Offset(size.width / 2f, 0f), Size(size.width / 2f, size.height / 2f))
                    drawRect(
                        scheme.secondary,
                        Offset(size.width / 2f, size.height / 2f),
                        Size(
                            size.width / 2f,
                            size.height / 2f,
                        ),
                    )
                }
                if (on) SIcon(Res.drawable.ic_check, tint = scheme.onPrimary, size = 22.dp)
            }
        }
    }
}
