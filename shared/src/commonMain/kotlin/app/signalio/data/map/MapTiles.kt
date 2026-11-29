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
package app.signalio.data.map

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.decodeToImageBitmap

enum class MapStyle { OFF, PLAN, SATELLITE }

interface TileFetcher {
    suspend fun fetch(url: String): ByteArray?
}

/** OpenStreetMap standard tiles (c) OpenStreetMap contributors; satellite imagery from Esri World Imagery. */
fun tileUrl(style: MapStyle, z: Int, x: Int, y: Int): String = when (style) {
    MapStyle.PLAN -> "https://tile.openstreetmap.org/$z/$x/$y.png"
    MapStyle.SATELLITE -> "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x"
    MapStyle.OFF -> ""
}

fun mapAttribution(style: MapStyle): String = when (style) {
    MapStyle.PLAN -> "(c) OpenStreetMap contributors"
    MapStyle.SATELLITE -> "Esri, Maxar, Earthstar Geographics"
    MapStyle.OFF -> ""
}

class TileCache(private val fetcher: TileFetcher, private val scope: CoroutineScope) {
    val tiles = mutableStateMapOf<String, ImageBitmap>()
    private val requested = HashSet<String>()

    /** Returns the decoded tile if available, otherwise starts loading it. Call from the UI thread. */
    fun get(url: String): ImageBitmap? {
        tiles[url]?.let { return it }
        if (requested.add(url)) {
            if (requested.size > 400) requested.clear()
            scope.launch {
                val bytes = fetcher.fetch(url) ?: return@launch
                val image = runCatching { bytes.decodeToImageBitmap() }.getOrNull() ?: return@launch
                if (tiles.size > 300) tiles.clear()
                tiles[url] = image
            }
        }
        return null
    }
}
