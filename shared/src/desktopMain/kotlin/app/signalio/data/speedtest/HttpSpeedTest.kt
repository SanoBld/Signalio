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
package app.signalio.data.speedtest

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.net.HttpURLConnection
import java.net.URL

/** HTTP speed test against Cloudflare's public speed endpoints. */
class HttpSpeedTest : SpeedTest {
    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 8_000
        }

    private fun mbps(bytes: Long, ns: Long): Float = (bytes * 8.0 / 1e6 / (ns.coerceAtLeast(1) / 1e9)).toFloat()

    private fun ping(): Int {
        val c = open("https://speed.cloudflare.com/__down?bytes=0")
        val t = System.nanoTime()
        c.responseCode
        c.disconnect()
        return ((System.nanoTime() - t) / 1_000_000).toInt()
    }

    override fun run(): Flow<SpeedState> = flow {
        var s = SpeedState(SpeedPhase.PING)
        emit(s)
        try {
            val pings = (1..4).map { ping() }.sorted()
            s = s.copy(phase = SpeedPhase.DOWNLOAD, pingMs = pings[pings.size / 2])
            emit(s)

            val d = open("https://speed.cloudflare.com/__down?bytes=100000000")
            d.inputStream.use { input ->
                val buf = ByteArray(64 * 1024)
                var total = 0L
                val start = System.nanoTime()
                var last = start
                while (true) {
                    val r = input.read(buf)
                    if (r < 0) break
                    total += r
                    val now = System.nanoTime()
                    if (now - last > 200_000_000L) {
                        last = now
                        emit(s.copy(downMbps = mbps(total, now - start)))
                    }
                    if (now - start > 8_000_000_000L) break
                }
                s = s.copy(downMbps = mbps(total, System.nanoTime() - start))
            }
            d.disconnect()
            s = s.copy(phase = SpeedPhase.UPLOAD)
            emit(s)

            val u = open("https://speed.cloudflare.com/__up").apply {
                doOutput = true
                requestMethod = "POST"
                setChunkedStreamingMode(64 * 1024)
            }
            val chunk = ByteArray(64 * 1024)
            var written = 0L
            val start = System.nanoTime()
            var last = start
            u.outputStream.use { out ->
                while (System.nanoTime() - start < 6_000_000_000L) {
                    out.write(chunk)
                    written += chunk.size
                    val now = System.nanoTime()
                    if (now - last > 200_000_000L) {
                        last = now
                        emit(s.copy(upMbps = mbps(written, now - start)))
                    }
                }
            }
            s = s.copy(upMbps = mbps(written, System.nanoTime() - start))
            runCatching { u.responseCode }
            u.disconnect()
            emit(s.copy(phase = SpeedPhase.DONE))
        } catch (e: java.io.IOException) {
            emit(s.copy(phase = SpeedPhase.DONE, error = e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)
}
