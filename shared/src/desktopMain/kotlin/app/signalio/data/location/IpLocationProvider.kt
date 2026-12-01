/*
 * Signalio
 * Copyright (C) 2026 Signalio Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package app.signalio.data.location

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.net.HttpURLConnection
import java.net.URL

/** Approximate desktop location from the public IP (no GPS on PC). Used to center the heatmap map. */
class IpLocationProvider : LocationProvider {
    override val isSupported = true

    override fun isAvailable() = true

    override fun locations(): Flow<GeoFix> =
        flow {
            while (true) {
                fetch()?.let { emit(it) }
                delay(10 * 60_000L)
            }
        }.flowOn(Dispatchers.IO)

    private fun fetch(): GeoFix? =
        runCatching {
            val c = URL("https://ipwho.is/?fields=success,latitude,longitude").openConnection() as HttpURLConnection
            c.connectTimeout = 5000
            c.readTimeout = 5000
            val body = c.inputStream.bufferedReader().use { it.readText() }
            if (!body.contains("\"success\":true")) {
                null
            } else {
                fun num(k: String) =
                    Regex("\"$k\":\\s*(-?[0-9.]+)")
                        .find(body)
                        ?.groupValues
                        ?.get(1)
                        ?.toDouble()
                val la = num("latitude")
                val lo = num("longitude")
                if (la == null || lo == null) null else GeoFix(la, lo, 5000f)
            }
        }.getOrNull()
}
