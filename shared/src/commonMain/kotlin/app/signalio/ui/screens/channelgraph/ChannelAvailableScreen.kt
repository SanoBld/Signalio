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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import app.signalio.core.model.WifiBand
import app.signalio.core.util.CountryChannels
import app.signalio.data.prefs.AppSettings
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_location_on
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings
import org.koin.compose.koinInject

/** Wi-Fi channels allowed in the chosen country, per band and width (ported from WiFiAnalyzer). */
@Composable
fun ChannelAvailableScreen(
    modifier: Modifier = Modifier,
    prefs: AppSettings = koinInject(),
) {
    val t = LocalStrings.current
    val code by prefs.countryCode.state.collectAsState()
    var picker by remember { mutableStateOf(false) }
    val country = CountryChannels.find(code)
    if (picker) CountryPickerDialog(code, { prefs.countryCode.value = it }) { picker = false }

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        SettingsGroup(
            "",
            listOf(
                SettingRow(
                    t.countryTitle,
                    country?.let { t.countryName(it) } ?: code,
                    Res.drawable.ic_location_on,
                    value = code,
                    onClick = { picker = true },
                    chevron = true,
                ),
            ),
        )
        listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6).forEach { band ->
            val rows =
                CountryChannels.widths(band).mapNotNull { w ->
                    val list = CountryChannels.channels(band, w, code)
                    if (list.isEmpty()) null else SettingRow("${w.mhz} MHz", list.joinToString(", "), dense = true)
                }
            SettingsGroup(band.label, rows.ifEmpty { listOf(SettingRow(t.noChannelsAllowed, dense = true)) })
        }
        Text(
            t.countryNote,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Country picker (used by the Country view and by the settings). */
@Composable
fun CountryPickerDialog(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val t = LocalStrings.current
    val sorted = remember(t) { CountryChannels.countries.sortedBy { t.countryName(it).lowercase() } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t.countryTitle) },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(sorted, key = { it.code }) { c ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(c.code)
                                onDismiss()
                            }.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(c.code == selected, {
                            onSelect(c.code)
                            onDismiss()
                        })
                        Text("${t.countryName(c)} (${c.code})", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { ExpressiveTextButton(onDismiss) { Text(t.close) } },
    )
}
