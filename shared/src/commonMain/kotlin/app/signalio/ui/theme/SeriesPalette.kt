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

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** Chart colors derived from the current Material You scheme. */
@Composable
fun rememberSeriesPalette(): List<Color> {
    val cs = MaterialTheme.colorScheme
    return remember(cs) {
        listOf(
            cs.primary,
            cs.tertiary,
            cs.secondary,
            cs.error,
            lerp(cs.primary, cs.tertiary, 0.5f),
            lerp(cs.secondary, cs.error, 0.5f),
            lerp(cs.tertiary, cs.error, 0.5f),
            lerp(cs.primary, cs.secondary, 0.5f),
        )
    }
}

/** Stable color per network for the whole session. */
object SeriesIndex {
    private val map = HashMap<String, Int>()

    fun of(key: String): Int = map.getOrPut(key) { map.size }
}

fun List<Color>.forKey(key: String): Color = this[SeriesIndex.of(key) % size]
