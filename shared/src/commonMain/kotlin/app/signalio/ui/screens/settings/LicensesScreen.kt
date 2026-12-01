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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings

private class Credit(
    val name: String,
    val holder: String,
    val license: String,
    val url: String? = null,
)

private val projects =
    listOf(
        Credit(
            "WiFiAnalyzer",
            "VREM Software Development",
            "GPL-3.0-or-later",
            "https://github.com/VREMSoftwareDevelopment/WiFiAnalyzer",
        ),
        Credit("Metrolist", "Metrolist contributors", "GPL-3.0", "https://github.com/MetrolistGroup/Metrolist"),
        Credit("WaveScope", "WaveScope Contributors", "MIT", "https://github.com/yurividal/WaveScope"),
        Credit("wifi-heatmapper", "Daniel Hnyk", "MIT", "https://github.com/hnykda/wifi-heatmapper"),
        Credit("Material Symbols / Material Design Icons", "Google", "Apache-2.0"),
    )

private val fonts =
    listOf(
        Credit("Inter", "The Inter Project Authors", "OFL-1.1"),
        Credit("Maple Mono", "subframe7536", "OFL-1.1"),
        Credit("Google Sans Flex", "The Google Sans Flex Authors", "OFL-1.1"),
    )

private val libraries =
    listOf(
        Credit("Kotlin, kotlinx (coroutines, serialization, datetime)", "JetBrains", "Apache-2.0"),
        Credit("Compose Multiplatform, Material 3", "JetBrains, Google", "Apache-2.0"),
        Credit("AndroidX (core, activity, WorkManager)", "Google", "Apache-2.0"),
        Credit("Koin", "Kotzilla / InsertKoin", "Apache-2.0"),
        Credit("Coil", "Coil Contributors", "Apache-2.0"),
        Credit("Compose Shimmer", "Valentin Ilk", "Apache-2.0"),
        Credit("Multiplatform Settings", "Russell Wolf", "Apache-2.0"),
        Credit("Timber", "Jake Wharton", "Apache-2.0"),
        Credit("MaterialKolor", "Jordon de Hoog", "MIT"),
        Credit("FileKit", "Vincent Guillebaud", "MIT"),
    )

private val data =
    listOf(
        Credit("OpenStreetMap", "OpenStreetMap contributors", "ODbL-1.0"),
        Credit("Esri World Imagery", "Esri, Maxar, Earthstar Geographics", "Esri terms"),
        Credit("IEEE OUI registry (via WiFiAnalyzer)", "IEEE", "GPL-3.0-or-later"),
    )

@Composable
private fun List<Credit>.rows(): List<SettingRow> {
    val uri = androidx.compose.ui.platform.LocalUriHandler.current
    return map { c ->
        SettingRow(
            c.name,
            if (c.url != null) c.holder + " · " + c.url.removePrefix("https://") else c.holder,
            value = c.license,
            dense = true,
            onClick = c.url?.let { u -> { runCatching { uri.openUri(u) } } },
        )
    }
}

@Composable
fun ColumnScope.LicensesContent() {
    val t = LocalStrings.current
    Text(
        t.licensesIntro,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    SettingsGroup(t.credits, projects.rows())
    SettingsGroup(t.font, fonts.rows())
    SettingsGroup(t.openSourceLibs, libraries.rows())
    SettingsGroup(t.dataAttribution, data.rows())
    ExpressiveCard(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                t.licenseNoteMetrolist,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}
