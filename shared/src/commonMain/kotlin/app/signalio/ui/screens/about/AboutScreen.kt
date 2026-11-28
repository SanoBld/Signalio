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
package app.signalio.ui.screens.about

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun AboutScreen() {
    Column {
        Text("Signalio - GPL-3.0-or-later", style = MaterialTheme.typography.bodyMedium)
        Text(
            "Based on WiFiAnalyzer (VREM Software Development, GPL-3.0+) and Metrolist (GPL-3.0). " +
                "Icons from WiFiAnalyzer / Material Design Icons (Apache-2.0). " +
                "Heatmap concepts from wifi-heatmapper and WaveScope (MIT).",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
