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
package app.signalio.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

private val Weak = Color(0xFFE53935)
private val Mid = Color(0xFFFFB300)
private val Strong = Color(0xFF43A047)

/** Red (-95 dBm) -> amber -> green (-45 dBm). */
fun signalColor(dbm: Float): Color {
    val t = ((dbm.coerceIn(-95f, -45f) + 95f) / 50f)
    return if (t < 0.5f) lerp(Weak, Mid, t * 2f) else lerp(Mid, Strong, (t - 0.5f) * 2f)
}
