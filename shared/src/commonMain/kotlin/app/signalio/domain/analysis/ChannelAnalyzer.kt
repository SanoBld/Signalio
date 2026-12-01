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
package app.signalio.domain.analysis

import app.signalio.core.model.ChannelRating
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Channels
import kotlin.math.abs

class ChannelAnalyzer {
    /** Lower score = more crowded. Score 0..10. */
    fun rate(
        networks: List<WifiNetwork>,
        band: WifiBand,
    ): List<ChannelRating> {
        val candidates =
            when (band) {
                WifiBand.GHZ_2_4 -> Channels.channels24
                WifiBand.GHZ_5 -> Channels.channels5
                WifiBand.GHZ_6 -> Channels.channels6
                WifiBand.UNKNOWN -> emptyList()
            }
        val inBand = networks.filter { it.band == band }
        val reach = if (band == WifiBand.GHZ_2_4) 4 else 0
        return candidates.map { ch ->
            val overlapping = inBand.filter { abs(it.channel - ch) <= reach }
            val load = overlapping.sumOf { (100 + it.rssi).coerceAtLeast(0) }
            ChannelRating(ch, band, overlapping.size, (10f - load / 40f).coerceIn(0f, 10f))
        }
    }

    fun best(
        networks: List<WifiNetwork>,
        band: WifiBand,
    ): ChannelRating? = rate(networks, band).maxByOrNull { it.score }
}
