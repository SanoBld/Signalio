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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.data.prefs.AppSettings
import app.signalio.data.prefs.ThemeMode
import app.signalio.ui.screens.about.AboutScreen
import org.koin.compose.koinInject

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, settings: AppSettings = koinInject()) {
    val interval by settings.scanIntervalSec.collectAsState()
    val mode by settings.themeMode.collectAsState()
    Column(
        modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Scan interval: $interval s", style = MaterialTheme.typography.titleMedium)
        Slider(interval.toFloat(), { settings.scanIntervalSec.value = it.toInt() }, valueRange = 2f..30f)
        Text("Android limits foreground scans (about 4 per 2 minutes).", style = MaterialTheme.typography.bodySmall)
        Text("Theme", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { m ->
                FilterChip(mode == m, { settings.themeMode.value = m }, { Text(m.name.lowercase().replaceFirstChar { it.uppercase() }) })
            }
        }
        AboutScreen()
    }
}
