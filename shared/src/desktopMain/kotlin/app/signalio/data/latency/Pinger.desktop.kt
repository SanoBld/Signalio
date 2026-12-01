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

import app.signalio.data.scanner.runCommand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.InetSocketAddress
import java.net.Socket

actual fun createPinger(): Pinger = DesktopPinger

private object DesktopPinger : Pinger {
    private val os = System.getProperty("os.name").orEmpty().lowercase()
    private val windows = "win" in os
    private val mac = "mac" in os || "darwin" in os

    /** Set when the system ping cannot run at all: TCP probes are used from then on. */
    @Volatile private var noSystemPing = false

    override suspend fun ping(
        host: String,
        timeoutMs: Int,
    ): Float? =
        withContext(Dispatchers.IO) {
            if (!noSystemPing) {
                val cmd =
                    when {
                        windows -> arrayOf("ping", "-n", "1", "-w", timeoutMs.toString(), host)
                        mac -> arrayOf("ping", "-c", "1", "-W", timeoutMs.toString(), host)
                        else -> arrayOf("ping", "-c", "1", "-W", ((timeoutMs + 999) / 1000).toString(), host)
                    }
                val out = runCommand(*cmd, timeoutSec = 3)
                if (out.isNotBlank() &&
                    !out.contains("not permitted", ignoreCase = true)
                ) {
                    return@withContext parsePingOutput(out)
                }
                noSystemPing = true
            }
            tcpProbe(host, timeoutMs)
        }

    override suspend fun defaultGateway(): String? =
        withContext(Dispatchers.IO) {
            val ip = """(\d{1,3}(?:\.\d{1,3}){3})"""
            when {
                windows -> {
                    // "0.0.0.0  0.0.0.0  <gateway>  <interface>  <metric>": keep the lowest metric.
                    Regex("""^\s*0\.0\.0\.0\s+0\.0\.0\.0\s+$ip\s+\S+\s+(\d+)""", RegexOption.MULTILINE)
                        .findAll(runCommand("route", "print", "-4", "0.0.0.0"))
                        .minByOrNull { it.groupValues[2].toIntOrNull() ?: Int.MAX_VALUE }
                        ?.groupValues
                        ?.get(1)
                }
                mac ->
                    Regex(
                        """gateway:\s*$ip""",
                    ).find(runCommand("route", "-n", "get", "default"))?.groupValues?.get(1)
                else ->
                    Regex(
                        """default via $ip""",
                    ).find(runCommand("ip", "route", "show", "default"))?.groupValues?.get(1)
            }
        }
}

/**
 * Round trip measured with a TCP connection attempt (DNS port, then HTTP). A refused connection
 * still answers, so it still measures the latency.
 */
internal fun tcpProbe(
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
            if (ms < timeoutMs) return ms // refused: the host answered
        } catch (_: Exception) {
            // timeout or unreachable on this port: try the next one
        }
    }
    return null
}
