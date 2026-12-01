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
package app.signalio.data.latency

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit

actual fun createPinger(): Pinger = AndroidPinger

private object AndroidPinger : Pinger {
    /** Set when the device has no usable ping binary: TCP probes are used from then on. */
    @Volatile private var noSystemPing = false

    override suspend fun ping(
        host: String,
        timeoutMs: Int,
    ): Float? =
        withContext(Dispatchers.IO) {
            if (!noSystemPing) {
                val out =
                    runCatching {
                        val p =
                            ProcessBuilder(
                                "/system/bin/ping",
                                "-c",
                                "1",
                                "-W",
                                ((timeoutMs + 999) / 1000).toString(),
                                host,
                            ).redirectErrorStream(true)
                                .start()
                        val text = p.inputStream.bufferedReader().readText()
                        p.waitFor(3, TimeUnit.SECONDS)
                        text
                    }.getOrNull()
                if (!out.isNullOrBlank() &&
                    !out.contains("not permitted", ignoreCase = true) &&
                    !out.contains("permission denied", ignoreCase = true)
                ) {
                    return@withContext parsePingOutput(out)
                }
                noSystemPing = true
            }
            tcpProbe(host, timeoutMs)
        }

    // The scanner already reads the gateway from DHCP (ConnectionInfo.gateway); nothing better here.
    override suspend fun defaultGateway(): String? = null
}

/** Round trip measured with a TCP connection attempt; a refused connection still measures latency. */
private fun tcpProbe(
    host: String,
    timeoutMs: Int,
): Float? {
    for (port in intArrayOf(53, 80, 443)) {
        val start = System.nanoTime()
        try {
            Socket().use { it.connect(InetSocketAddress(host, port), timeoutMs) }
            return (System.nanoTime() - start) / 1_000_000f
        } catch (_: ConnectException) {
            val ms = (System.nanoTime() - start) / 1_000_000f
            if (ms < timeoutMs) return ms
        } catch (_: Exception) {
            // timeout or unreachable on this port: try the next one
        }
    }
    return null
}
