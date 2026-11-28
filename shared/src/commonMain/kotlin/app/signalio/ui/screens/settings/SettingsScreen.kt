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

import androidx.compose.foundation.background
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
import app.signalio.ui.screens.speedtest.SpeedServerPicker
import org.koin.compose.koinInject

private enum class Dlg { Theme, Style, Font, Signal, Distance, Speed, History, Band, Duration, Server, ClearFavorites, Reset }

const val APP_VERSION = "0.1.0"

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, s: AppSettings = koinInject()) {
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
            "Appearance",
            listOf(
                SettingRow("Theme", "Light, dark or follow the system", Res.drawable.ic_brightness_low, theme.label, { dlg = Dlg.Theme }),
                SettingRow(
                    "Dynamic color", "Material You colors from your wallpaper (Android 12+)", Res.drawable.ic_color_lens,
                    onClick = { s.dynamicColor.value = !dynamic },
                    trailing = { Switch(dynamic, { s.dynamicColor.value = it }) },
                ),
                SettingRow("Palette style", "How colors are generated from the accent", Res.drawable.ic_color_lens, style.label, { dlg = Dlg.Style }),
                SettingRow(
                    "Accent color", "Used when dynamic color is off or unavailable", Res.drawable.ic_color_lens,
                    bottom = { AccentPicker(accent) { s.accent.value = it } },
                ),
                SettingRow(
                    "Pure black", "True black background in dark mode", Res.drawable.ic_brightness_low,
                    onClick = { s.pureBlack.value = !black },
                    trailing = { Switch(black, { s.pureBlack.value = it }) },
                ),
                SettingRow("Font", "Typeface used across the app", Res.drawable.ic_language, font.label, { dlg = Dlg.Font }),
            ),
        )
        SettingsGroup(
            "Units",
            listOf(
                SettingRow("Signal strength", null, Res.drawable.ic_network_wifi, signal.label, { dlg = Dlg.Signal }),
                SettingRow("Distance", "Estimated distance to access points", Res.drawable.ic_location_on, dist.label, { dlg = Dlg.Distance }),
                SettingRow("Speed", null, Res.drawable.ic_fast_forward, if (speed == SpeedUnit.MBPS) "Mbps" else "MB/s", { dlg = Dlg.Speed }),
            ),
        )
        SettingsGroup(
            "Scanning",
            listOf(
                SettingRow(
                    "Scan interval", "Android limits foreground scans (about 4 per 2 minutes)", Res.drawable.ic_reset, "$interval s",
                    bottom = { Slider(interval.toFloat(), { s.scanIntervalSec.value = it.toInt() }, valueRange = 2f..30f) },
                ),
                SettingRow(
                    "Show hidden networks", "Networks that do not broadcast a name", Res.drawable.ic_filter_list,
                    onClick = { s.showHidden.value = !hidden },
                    trailing = { Switch(hidden, { s.showHidden.value = it }) },
                ),
                SettingRow("History length", "Samples kept for the time graph", Res.drawable.ic_show_chart, "$history", { dlg = Dlg.History }),
                SettingRow("Default band", "Used by channel graph and rating", Res.drawable.ic_insert_chart, band.label, { dlg = Dlg.Band }),
            ),
        )
        SettingsGroup(
            "Speed test",
            listOf(
                SettingRow(
                    "Test server", "Where speed is measured", Res.drawable.ic_network_wifi,
                    SpeedServers.all.firstOrNull { it.id == serverId }?.name ?: "Cloudflare", { dlg = Dlg.Server },
                ),
                SettingRow("Test duration", "Per phase (download, upload)", Res.drawable.ic_fast_forward, "$duration s", { dlg = Dlg.Duration }),
            ),
        )
        SettingsGroup(
            "Data",
            listOf(
                SettingRow(
                    "Favorite networks", "${favs.size} saved", Res.drawable.ic_star,
                    onClick = if (favs.isEmpty()) null else ({ dlg = Dlg.ClearFavorites }),
                    value = if (favs.isEmpty()) null else "Clear",
                ),
            ),
        )
        SettingsGroup(
            "About",
            listOf(
                SettingRow("Signalio", "Modern Wi-Fi analyzer", Res.drawable.ic_info_outline, APP_VERSION),
                SettingRow("License", "GPL-3.0-or-later. Based on WiFiAnalyzer and Metrolist.", Res.drawable.ic_language),
                SettingRow("Credits", "Heatmap ideas from wifi-heatmapper and WaveScope (MIT). Fonts: Inter, Maple Mono (OFL).", Res.drawable.ic_group),
                SettingRow("Reset settings", "Restore all defaults", Res.drawable.ic_reset, onClick = { dlg = Dlg.Reset }),
            ),
        )
    }

    when (dlg) {
        Dlg.Theme -> ChoiceDialog("Theme", ThemeMode.entries, { it.label }, theme, { s.themeMode.value = it }) { dlg = null }
        Dlg.Style -> ChoiceDialog("Palette style", ThemePaletteStyle.entries, { it.label }, style, { s.themeStyle.value = it }) { dlg = null }
        Dlg.Font -> ChoiceDialog("Font", FontOption.entries, { it.label }, font, { s.font.value = it }) { dlg = null }
        Dlg.Signal -> ChoiceDialog("Signal strength", SignalUnit.entries, { it.label }, signal, { s.signalUnit.value = it }) { dlg = null }
        Dlg.Distance -> ChoiceDialog("Distance", DistanceUnit.entries, { it.label }, dist, { s.distanceUnit.value = it }) { dlg = null }
        Dlg.Speed -> ChoiceDialog("Speed", SpeedUnit.entries, { it.label }, speed, { s.speedUnit.value = it }) { dlg = null }
        Dlg.History -> ChoiceDialog("History length", listOf(60, 120, 300, 600), { "$it samples" }, history, { s.historySize.value = it }) { dlg = null }
        Dlg.Duration -> ChoiceDialog("Test duration", listOf(5, 8, 15, 30), { "$it seconds" }, duration, { s.speedDuration.value = it }) { dlg = null }
        Dlg.Band -> ChoiceDialog(
            "Default band", listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6), { it.label }, band,
            { s.defaultBand.value = it },
        ) { dlg = null }
        Dlg.Server -> SpeedServerPicker(s) { dlg = null }
        Dlg.ClearFavorites -> AlertDialog(
            onDismissRequest = { dlg = null },
            title = { Text("Clear favorites?") },
            text = { Text("All favorite networks will be removed.") },
            confirmButton = { TextButton({ s.favorites.value = emptySet(); dlg = null }) { Text("Clear") } },
            dismissButton = { TextButton({ dlg = null }) { Text("Cancel") } },
        )
        Dlg.Reset -> AlertDialog(
            onDismissRequest = { dlg = null },
            title = { Text("Reset settings?") },
            text = { Text("All settings return to their default values.") },
            confirmButton = { TextButton({ s.resetAll(); dlg = null }) { Text("Reset") } },
            dismissButton = { TextButton({ dlg = null }) { Text("Cancel") } },
        )
        null -> Unit
    }
}

@Composable
private fun AccentPicker(selected: Accent, onSelect: (Accent) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(Accent.entries) { a ->
            val on = a == selected
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color(a.argb))
                    .then(if (on) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                    .clickable { onSelect(a) },
                contentAlignment = Alignment.Center,
            ) {
                if (on) SIcon(Res.drawable.ic_check, tint = Color.White, size = 20.dp)
            }
        }
    }
}
