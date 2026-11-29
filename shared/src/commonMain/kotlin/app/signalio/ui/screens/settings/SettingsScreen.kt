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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.luminance
import app.signalio.ui.theme.toKolor
import com.materialkolor.material3.dynamicColorScheme
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiBand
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
import app.signalio.shared.res.ic_brightness_low
import app.signalio.shared.res.ic_check
import app.signalio.shared.res.ic_color_lens
import app.signalio.shared.res.ic_fast_forward
import app.signalio.shared.res.ic_filter_list
import app.signalio.shared.res.ic_group
import app.signalio.shared.res.ic_info_outline
import app.signalio.shared.res.ic_insert_chart
import app.signalio.shared.res.ic_language
import app.signalio.shared.res.ic_location_on
import app.signalio.shared.res.ic_network_wifi
import app.signalio.shared.res.ic_reset
import app.signalio.shared.res.ic_show_chart
import app.signalio.shared.res.ic_star
import app.signalio.ui.components.ChoiceDialog
import app.signalio.ui.components.SIcon
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.screens.speedtest.SpeedServerPicker
import org.koin.compose.koinInject

private enum class Dlg { Language, Theme, Style, Font, Signal, Distance, Speed, History, Band, Duration, Server, ClearFavorites, Reset }

const val APP_VERSION = "0.1.0"

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, s: AppSettings = koinInject()) {
    val t = LocalStrings.current
    val lang by s.language.state.collectAsState()
    val theme by s.themeMode.state.collectAsState()
    val style by s.themeStyle.state.collectAsState()
    val font by s.font.state.collectAsState()
    val dynamic by s.dynamicColor.state.collectAsState()
    val black by s.pureBlack.state.collectAsState()
    val accent by s.accent.state.collectAsState()
    val signal by s.signalUnit.state.collectAsState()
    val dist by s.distanceUnit.state.collectAsState()
    val speed by s.speedUnit.state.collectAsState()
    val interval by s.scanIntervalSec.state.collectAsState()
    val hidden by s.showHidden.state.collectAsState()
    val history by s.historySize.state.collectAsState()
    val band by s.defaultBand.state.collectAsState()
    val duration by s.speedDuration.state.collectAsState()
    val serverId by s.speedServer.state.collectAsState()
    val favs by s.favorites.state.collectAsState()
    var dlg by remember { mutableStateOf<Dlg?>(null) }

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        SettingsGroup(
            t.secAppearance,
            listOf(
                SettingRow(t.language, t.languageDesc, Res.drawable.ic_language, t.languageLabel(lang), { dlg = Dlg.Language }),
                SettingRow(t.theme, t.themeDesc, Res.drawable.ic_brightness_low, t.themeModeLabel(theme), { dlg = Dlg.Theme }),
                SettingRow(
                    t.dynamicColor, t.dynamicColorDesc, Res.drawable.ic_color_lens,
                    onClick = { s.dynamicColor.value = !dynamic },
                    trailing = { Switch(dynamic, { s.dynamicColor.value = it }) },
                ),
                SettingRow(t.paletteStyle, t.paletteStyleDesc, Res.drawable.ic_color_lens, t.paletteLabel(style), { dlg = Dlg.Style }),
                SettingRow(
                    t.accentColor, t.accentDesc, Res.drawable.ic_color_lens,
                    bottom = { AccentPicker(accent, style) { s.accent.value = it } },
                ),
                SettingRow(
                    t.pureBlack, t.pureBlackDesc, Res.drawable.ic_brightness_low,
                    onClick = { s.pureBlack.value = !black },
                    trailing = { Switch(black, { s.pureBlack.value = it }) },
                ),
                SettingRow(t.font, t.fontDesc, Res.drawable.ic_language, t.fontLabel(font), { dlg = Dlg.Font }),
            ),
        )
        SettingsGroup(
            t.secUnits,
            listOf(
                SettingRow(t.signalUnit, null, Res.drawable.ic_network_wifi, t.signalUnitLabel(signal), { dlg = Dlg.Signal }),
                SettingRow(t.distanceUnit, t.distanceDesc, Res.drawable.ic_location_on, t.distanceUnitLabel(dist), { dlg = Dlg.Distance }),
                SettingRow(t.speedUnit, null, Res.drawable.ic_fast_forward, if (speed == SpeedUnit.MBPS) "Mbps" else "MB/s", { dlg = Dlg.Speed }),
            ),
        )
        SettingsGroup(
            t.secScanning,
            listOf(
                SettingRow(
                    t.scanInterval, t.scanIntervalDesc, Res.drawable.ic_reset, "$interval s",
                    bottom = { Slider(interval.toFloat(), { s.scanIntervalSec.value = it.toInt() }, valueRange = 2f..30f) },
                ),
                SettingRow(
                    t.showHidden, t.showHiddenDesc, Res.drawable.ic_filter_list,
                    onClick = { s.showHidden.value = !hidden },
                    trailing = { Switch(hidden, { s.showHidden.value = it }) },
                ),
                SettingRow(t.historyLength, t.historyLengthDesc, Res.drawable.ic_show_chart, "$history", { dlg = Dlg.History }),
                SettingRow(t.defaultBand, t.defaultBandDesc, Res.drawable.ic_insert_chart, band.label, { dlg = Dlg.Band }),
            ),
        )
        SettingsGroup(
            t.secSpeed,
            listOf(
                SettingRow(
                    t.testServer, t.testServerDesc, Res.drawable.ic_network_wifi,
                    SpeedServers.all.firstOrNull { it.id == serverId }?.name ?: "Cloudflare", { dlg = Dlg.Server },
                ),
                SettingRow(t.testDuration, t.testDurationDesc, Res.drawable.ic_fast_forward, t.seconds(duration), { dlg = Dlg.Duration }),
            ),
        )
        SettingsGroup(
            t.secData,
            listOf(
                SettingRow(
                    t.favoriteNetworks, t.savedCount(favs.size), Res.drawable.ic_star,
                    onClick = if (favs.isEmpty()) null else ({ dlg = Dlg.ClearFavorites }),
                    value = if (favs.isEmpty()) null else t.clearAction,
                ),
            ),
        )
        SettingsGroup(
            t.secAbout,
            listOf(
                SettingRow("Signalio", t.tagline, Res.drawable.ic_info_outline, APP_VERSION),
                SettingRow(t.license, t.licenseDesc, Res.drawable.ic_language),
                SettingRow(t.credits, t.creditsDesc, Res.drawable.ic_group),
                SettingRow(t.resetSettings, t.resetSettingsDesc, Res.drawable.ic_reset, onClick = { dlg = Dlg.Reset }),
            ),
        )
    }

    when (dlg) {
        Dlg.Language -> ChoiceDialog(t.language, AppLanguage.entries, { t.languageLabel(it) }, lang, { s.language.value = it }) { dlg = null }
        Dlg.Theme -> ChoiceDialog(t.theme, ThemeMode.entries, { t.themeModeLabel(it) }, theme, { s.themeMode.value = it }) { dlg = null }
        Dlg.Style -> ChoiceDialog(t.paletteStyle, ThemePaletteStyle.entries, { t.paletteLabel(it) }, style, { s.themeStyle.value = it }) { dlg = null }
        Dlg.Font -> ChoiceDialog(t.font, FontOption.entries, { t.fontLabel(it) }, font, { s.font.value = it }) { dlg = null }
        Dlg.Signal -> ChoiceDialog(t.signalUnit, SignalUnit.entries, { t.signalUnitLabel(it) }, signal, { s.signalUnit.value = it }) { dlg = null }
        Dlg.Distance -> ChoiceDialog(t.distanceUnit, DistanceUnit.entries, { t.distanceUnitLabel(it) }, dist, { s.distanceUnit.value = it }) { dlg = null }
        Dlg.Speed -> ChoiceDialog(t.speedUnit, SpeedUnit.entries, { t.speedUnitLabel(it) }, speed, { s.speedUnit.value = it }) { dlg = null }
        Dlg.History -> ChoiceDialog(t.historyLength, listOf(60, 120, 300, 600), { t.samples(it) }, history, { s.historySize.value = it }) { dlg = null }
        Dlg.Duration -> ChoiceDialog(t.testDuration, listOf(5, 8, 15, 30), { t.seconds(it) }, duration, { s.speedDuration.value = it }) { dlg = null }
        Dlg.Band -> ChoiceDialog(
            t.defaultBand, listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6), { it.label }, band,
            { s.defaultBand.value = it },
        ) { dlg = null }
        Dlg.Server -> SpeedServerPicker(s) { dlg = null }
        Dlg.ClearFavorites -> AlertDialog(
            onDismissRequest = { dlg = null },
            title = { Text(t.clearFavTitle) },
            text = { Text(t.clearFavBody) },
            confirmButton = { TextButton({ s.favorites.value = emptySet(); dlg = null }) { Text(t.clearAction) } },
            dismissButton = { TextButton({ dlg = null }) { Text(t.cancel) } },
        )
        Dlg.Reset -> AlertDialog(
            onDismissRequest = { dlg = null },
            title = { Text(t.resetTitle) },
            text = { Text(t.resetBody) },
            confirmButton = { TextButton({ s.resetAll(); dlg = null }) { Text(t.resetAction) } },
            dismissButton = { TextButton({ dlg = null }) { Text(t.cancel) } },
        )
        null -> Unit
    }
}

@Composable
private fun AccentPicker(selected: Accent, style: ThemePaletteStyle, onSelect: (Accent) -> Unit) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(Accent.entries) { a ->
            val on = a == selected
            val scheme = remember(a, style, dark) { dynamicColorScheme(seedColor = Color(a.argb), isDark = dark, style = style.toKolor()) }
            Box(
                Modifier.size(48.dp).clip(CircleShape)
                    .then(if (on) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                    .clickable { onSelect(a) },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize().padding(if (on) 4.dp else 0.dp).clip(CircleShape)) {
                    drawRect(scheme.primary, Offset.Zero, Size(size.width / 2f, size.height))
                    drawRect(scheme.tertiary, Offset(size.width / 2f, 0f), Size(size.width / 2f, size.height / 2f))
                    drawRect(scheme.secondary, Offset(size.width / 2f, size.height / 2f), Size(size.width / 2f, size.height / 2f))
                }
                if (on) SIcon(Res.drawable.ic_check, tint = scheme.onPrimary, size = 20.dp)
            }
        }
    }
}
