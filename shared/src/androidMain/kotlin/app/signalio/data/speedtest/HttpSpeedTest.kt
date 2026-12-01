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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/** Multi-connection HTTP speed test. Uses browser-like headers because some servers reject Java's default agent. */
class HttpSpeedTest : SpeedTest {
    private val agent = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36"

    private fun open(
        url: String,
        method: String = "GET",
        range: Boolean = false,
    ): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 8_000
        c.readTimeout = 10_000
        c.requestMethod = method
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", agent)
        c.setRequestProperty("Accept", "*/*")
        c.setRequestProperty("Accept-Encoding", "identity")
        if (range) c.setRequestProperty("Range", "bytes=0-0")
        if (c.url.host.endsWith("cloudflare.com")) {
            c.setRequestProperty("Origin", "https://speed.cloudflare.com")
            c.setRequestProperty("Referer", "https://speed.cloudflare.com/")
        }
        return c
    }

    private fun check(c: HttpURLConnection) {
        val code = c.responseCode
        if (code !in 200..299) throw IOException("The server answered HTTP $code")
    }

    private fun hostOf(url: String): String = runCatching { URL(url).host }.getOrDefault("")

    private fun trace(): Pair<String, String> {
        val c = open("https://speed.cloudflare.com/cdn-cgi/trace")
        val text = c.inputStream.bufferedReader().use { it.readText() }
        c.disconnect()

        fun field(k: String) =
            text
                .lineSequence()
                .firstOrNull { it.startsWith("$k=") }
                ?.substringAfter("=")
                ?.trim()
                .orEmpty()
        val place = listOf(field("colo"), field("loc")).filter { it.isNotBlank() }.joinToString(", ")
        return field("ip") to place
    }

    private fun mbps(
        bytes: Long,
        ns: Long,
    ): Float = (bytes * 8.0 / 1e6 / (ns.coerceAtLeast(1L) / 1e9)).toFloat()

    private fun pingOnce(server: SpeedServer): Int {
        val c = if (server.pingUrl != null) open(server.pingUrl) else open(server.downloadUrl, range = true)
        val t = System.nanoTime()
        check(c)
        val ms = ((System.nanoTime() - t) / 1_000_000L).toInt()
        c.disconnect()
        return ms
    }

    override fun run(
        server: SpeedServer,
        durationSec: Int,
    ): Flow<SpeedState> =
        flow {
            val t0 = System.nanoTime()
            var s = SpeedState(SpeedPhase.PING, serverHost = hostOf(server.downloadUrl))
            emit(s)
            try {
                if (server.downloadUrl.isBlank()) throw IOException("No download URL configured for this server")
                val samples = (1..6).map { pingOnce(server) }.drop(1)
                val sorted = samples.sorted()
                val jitter =
                    if (samples.size >
                        1
                    ) {
                        samples.zipWithNext { a, b -> kotlin.math.abs(a - b) }.average().toInt()
                    } else {
                        0
                    }
                s =
                    s.copy(
                        phase = SpeedPhase.DOWNLOAD,
                        pingMs = sorted[sorted.size / 2],
                        jitterMs = jitter,
                        pingMinMs = sorted.first(),
                        pingMaxMs = sorted.last(),
                        pingAvgMs = samples.average().toInt(),
                    )
                if (s.serverHost.endsWith("cloudflare.com")) {
                    runCatching { trace() }.getOrNull()?.let { (ip, place) ->
                        s = s.copy(publicIp = ip, serverColo = place)
                    }
                }
                emit(s)

                val limitNs = durationSec.coerceIn(3, 30) * 1_000_000_000L
                val conns = ConcurrentLinkedQueue<HttpURLConnection>()
                val dl = ArrayList<Float>()
                val ul = ArrayList<Float>()

                // ---- download: 4 parallel connections ----
                val down = AtomicLong(0)
                val downFail = AtomicReference<String?>(null)
                coroutineScope {
                    val start = System.nanoTime()
                    val deadline = start + limitNs
                    val jobs =
                        List(4) {
                            launch(Dispatchers.IO) {
                                try {
                                    while (System.nanoTime() < deadline && isActive) {
                                        val c = open(server.downloadUrl)
                                        conns.add(c)
                                        check(c)
                                        c.inputStream.use { input ->
                                            val buf = ByteArray(64 * 1024)
                                            while (isActive && System.nanoTime() < deadline) {
                                                val r = input.read(buf)
                                                if (r < 0) break
                                                down.addAndGet(r.toLong())
                                            }
                                        }
                                        c.disconnect()
                                    }
                                } catch (e: IOException) {
                                    downFail.compareAndSet(null, e.message ?: "Network error")
                                }
                            }
                        }
                    while (System.nanoTime() < deadline && jobs.any { it.isActive }) {
                        delay(200)
                        val v = mbps(down.get(), System.nanoTime() - start)
                        dl.add(v)
                        emit(s.copy(downMbps = v, downSamples = dl.toList()))
                    }
                    conns.forEach { runCatching { it.disconnect() } }
                    conns.clear()
                    s =
                        s.copy(
                            downMbps = mbps(down.get(), System.nanoTime() - start),
                            downSamples = dl.toList(),
                            downPeak =
                                dl.maxOrNull() ?: 0f,
                            downBytes = down.get(),
                        )
                }
                if (down.get() == 0L) throw IOException(downFail.get() ?: "No data received from the server")

                // ---- upload ----
                val up = AtomicLong(0)
                var note: String? = null
                if (server.uploadUrl.isNullOrBlank()) {
                    note = "upload_unsupported"
                } else {
                    s = s.copy(phase = SpeedPhase.UPLOAD)
                    emit(s)
                    val upFail = AtomicReference<String?>(null)
                    coroutineScope {
                        val start = System.nanoTime()
                        val deadline = start + (limitNs * 3 / 4)
                        val chunk = ByteArray(64 * 1024)
                        val jobs =
                            List(3) {
                                launch(Dispatchers.IO) {
                                    try {
                                        val c = open(server.uploadUrl, "POST")
                                        conns.add(c)
                                        c.doOutput = true
                                        c.setChunkedStreamingMode(64 * 1024)
                                        c.setRequestProperty("Content-Type", "application/octet-stream")
                                        c.outputStream.use { out ->
                                            while (isActive && System.nanoTime() < deadline) {
                                                out.write(chunk)
                                                up.addAndGet(chunk.size.toLong())
                                            }
                                        }
                                        runCatching { c.responseCode }
                                        c.disconnect()
                                    } catch (e: IOException) {
                                        upFail.compareAndSet(null, e.message ?: "Network error")
                                    }
                                }
                            }
                        while (System.nanoTime() < deadline && jobs.any { it.isActive }) {
                            delay(200)
                            val v = mbps(up.get(), System.nanoTime() - start)
                            ul.add(v)
                            emit(s.copy(upMbps = v, upSamples = ul.toList()))
                        }
                        conns.forEach { runCatching { it.disconnect() } }
                        s =
                            s.copy(
                                upMbps = mbps(up.get(), System.nanoTime() - start),
                                upSamples = ul.toList(),
                                upPeak =
                                    ul.maxOrNull() ?: 0f,
                                upBytes = up.get(),
                            )
                    }
                    if (up.get() == 0L) {
                        s = s.copy(upMbps = 0f)
                        note = "upload_failed:" + (upFail.get() ?: "refused")
                    }
                }
                emit(
                    s.copy(
                        phase = SpeedPhase.DONE,
                        note = note,
                        finishedAtMs = System.currentTimeMillis(),
                        durationMs =
                            (System.nanoTime() - t0) / 1_000_000L,
                    ),
                )
            } catch (e: IOException) {
                emit(s.copy(phase = SpeedPhase.DONE, error = e.message ?: "Network error"))
            }
        }.flowOn(Dispatchers.IO)
}
