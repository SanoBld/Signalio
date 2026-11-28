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

import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_color_lens
import app.signalio.shared.res.ic_fast_forward
import app.signalio.shared.res.ic_insert_chart
import app.signalio.shared.res.ic_network_wifi
import app.signalio.shared.res.ic_settings
import org.jetbrains.compose.resources.DrawableResource

enum class Tab(val label: String, val icon: DrawableResource) {
    Networks("Networks", Res.drawable.ic_network_wifi),
    Channels("Channels", Res.drawable.ic_insert_chart),
    Heatmap("Heatmap", Res.drawable.ic_color_lens),
    Speed("Speed", Res.drawable.ic_fast_forward),
    Settings("Settings", Res.drawable.ic_settings),
}
