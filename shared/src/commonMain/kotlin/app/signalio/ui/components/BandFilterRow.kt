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
package app.signalio.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import app.signalio.core.model.WifiBand

@Composable
fun BandFilterRow(selected: WifiBand, onSelect: (WifiBand) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6).forEach { b ->
            FilterChip(selected == b, { onSelect(b) }, { Text(b.label) })
        }
    }
}

val SeriesColors = listOf(
    androidx.compose.ui.graphics.Color(0xFFE53935), androidx.compose.ui.graphics.Color(0xFF1E88E5),
    androidx.compose.ui.graphics.Color(0xFF43A047), androidx.compose.ui.graphics.Color(0xFFFB8C00),
    androidx.compose.ui.graphics.Color(0xFF8E24AA), androidx.compose.ui.graphics.Color(0xFF00ACC1),
    androidx.compose.ui.graphics.Color(0xFFD81B60), androidx.compose.ui.graphics.Color(0xFF6D4C41),
)

fun colorFor(key: String) = SeriesColors[(key.hashCode() and Int.MAX_VALUE) % SeriesColors.size]
