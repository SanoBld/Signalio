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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.signalio.core.model.WifiBand

private val Bands = listOf(WifiBand.GHZ_2_4, WifiBand.GHZ_5, WifiBand.GHZ_6)

@Composable
fun BandFilterRow(selected: WifiBand, modifier: Modifier = Modifier, onSelect: (WifiBand) -> Unit) {
<<<<<<< HEAD
    ExpressiveButtonGroup(Bands, selected, onSelect, label = { it.label }, modifier = modifier)
=======
    PillSegmented(Bands, selected, onSelect, label = { it.label }, modifier = modifier)
>>>>>>> ddc94ff20a6885060201d3c0d33282ee5b63ea79
}
