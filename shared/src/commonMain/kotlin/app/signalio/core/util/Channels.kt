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
package app.signalio.core.util

import app.signalio.core.model.ChannelWidth
import app.signalio.core.model.WifiBand

object Channels {
    fun bandOf(mhz: Int): WifiBand =
        when (mhz) {
            in 2400..2500 -> WifiBand.GHZ_2_4
            in 4900..5900 -> WifiBand.GHZ_5
            in 5925..7125 -> WifiBand.GHZ_6
            else -> WifiBand.UNKNOWN
        }

    fun channelOf(mhz: Int): Int =
        when {
            mhz == 2484 -> 14
            mhz in 2400..2500 -> (mhz - 2407) / 5
            mhz in 4900..5900 -> (mhz - 5000) / 5
            mhz in 5925..7125 -> (mhz - 5950) / 5
            else -> 0
        }

    fun widthFromMhz(mhz: Int): ChannelWidth = ChannelWidth.entries.firstOrNull { it.mhz == mhz } ?: ChannelWidth.MHZ_20

    /** Channels usable per band (non-overlapping set for 2.4 GHz is 1, 6, 11). */
    val channels24: List<Int> = (1..13).toList()
    val channels5: List<Int> =
        listOf(
            36,
            40,
            44,
            48,
            52,
            56,
            60,
            64,
            100,
            104,
            108,
            112,
            116,
            120,
            124,
            128,
            132,
            136,
            140,
            144,
            149,
            153,
            157,
            161,
            165,
        )
    val channels6: List<Int> = (1..233 step 4).toList()
}
