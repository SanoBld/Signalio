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

import app.signalio.core.model.SignalStrength

object Rssi {
    fun strength(dbm: Int): SignalStrength =
        when {
            dbm >= -55 -> SignalStrength.FOUR
            dbm >= -66 -> SignalStrength.THREE
            dbm >= -77 -> SignalStrength.TWO
            dbm >= -88 -> SignalStrength.ONE
            else -> SignalStrength.ZERO
        }

    fun percent(dbm: Int): Int = (2 * (dbm + 100)).coerceIn(0, 100)
}
