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
package app.signalio.ui.navigation

enum class Tab(val label: String, val glyph: String) {
    Networks("Networks", "\uD83D\uDCF6"),
    Channels("Channels", "\uD83D\uDCCA"),
    Rating("Rating", "\u2B50"),
    Time("Time", "\uD83D\uDCC8"),
    Settings("Settings", "\u2699"),
}
