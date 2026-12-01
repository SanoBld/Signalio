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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap

enum class MapStyle { OFF, PLAN, SATELLITE }

interface TileFetcher {
    suspend fun fetch(url: String): ByteArray?
}

/** OpenStreetMap standard tiles (c) OpenStreetMap contributors; satellite imagery from Esri World Imagery. */
fun tileUrl(
    style: MapStyle,
    z: Int,
    x: Int,
    y: Int,
): String =
    when (style) {
        MapStyle.PLAN -> "https://tile.openstreetmap.org/$z/$x/$y.png"
        MapStyle.SATELLITE -> "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x"
        MapStyle.OFF -> ""
    }

fun mapAttribution(style: MapStyle): String =
    when (style) {
        MapStyle.PLAN -> "(c) OpenStreetMap contributors"
        MapStyle.SATELLITE -> "Esri, Maxar, Earthstar Geographics"
        MapStyle.OFF -> ""
    }

/**
 * Decoded map tiles, least-recently-used first out. A decoded 256 px tile weighs 256 KB, so the
 * cap keeps the cache near 16 MB (it used to grow to 300 tiles, about 75 MB) while still holding
 * every tile of a full screen (at most 48 are drawn, see drawMap).
 */
class TileCache(
    private val fetcher: TileFetcher,
    private val scope: CoroutineScope,
) {
    val tiles = mutableStateMapOf<String, ImageBitmap>()

    /** Recency order of [tiles] (accessed from the UI thread only). */
    private val order = LinkedHashMap<String, Unit>(MAX_TILES, 0.75f)
    private val inFlight = HashSet<String>()

    /** Failed URLs, not retried until the next [trim] so an offline map does not refetch every frame. */
    private val failed = HashSet<String>()

    /** Returns the decoded tile if available, otherwise starts loading it. Call from the UI thread. */
    fun get(url: String): ImageBitmap? {
        tiles[url]?.let {
            order.remove(url)
            order[url] = Unit
            return it
        }
        if (url in failed || !inFlight.add(url)) return null
        scope.launch {
            val image = fetcher.fetch(url)?.let { bytes -> runCatching { bytes.decodeToImageBitmap() }.getOrNull() }
            withContext(Dispatchers.Main) {
                inFlight.remove(url)
                if (image == null) {
                    if (failed.size > 512) failed.clear()
                    failed.add(url)
                } else {
                    put(url, image, MAX_TILES)
                }
            }
        }
        return null
    }

    private fun put(
        url: String,
        image: ImageBitmap,
        max: Int,
    ) {
        order.remove(url)
        order[url] = Unit
        tiles[url] = image
        evictTo(max)
    }

    private fun evictTo(max: Int) {
        val it = order.keys.iterator()
        while (order.size > max && it.hasNext()) {
            val eldest = it.next()
            it.remove()
            tiles.remove(eldest)
        }
    }

    /**
     * Frees most of the memory: keeps only the [keep] most recent tiles. Called when the app goes to
     * the background or the system is short of memory. Call from the UI thread.
     */
    fun trim(keep: Int = 0) {
        evictTo(keep)
        failed.clear()
    }

    private companion object {
        const val MAX_TILES = 64
    }
}
