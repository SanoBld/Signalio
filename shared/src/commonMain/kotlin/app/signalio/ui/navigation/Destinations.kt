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

sealed interface Destination {
    data object Networks : Destination
    data object ChannelGraph : Destination
    data object ChannelRating : Destination
    data object TimeGraph : Destination
    data object Heatmap : Destination
    data object SpeedTest : Destination
    data object Vendors : Destination
    data object Settings : Destination
    data object About : Destination
}
