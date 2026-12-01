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

import kotlin.math.abs
import kotlin.math.roundToInt

/** Platform probe: one round trip to a host, and the default gateway of the active network. */
interface Pinger {
    /** Round-trip time in milliseconds, or null if the probe was lost / timed out. */
    suspend fun ping(
        host: String,
        timeoutMs: Int,
    ): Float?

    /** IPv4 address of the default gateway (the router), or null if unknown. */
    suspend fun defaultGateway(): String?
}

expect fun createPinger(): Pinger

/**
 * Reads the round-trip time from the output of a system `ping` sent once. Works with the localized
 * Windows output ("time=12ms", "temps=12 ms", "Zeit<1ms", "时间=3ms") and the BSD / Linux one
 * ("time=12.3 ms"). Returns null when no reply came back (no TTL in the output).
 */
fun parsePingOutput(output: String): Float? {
    val reply = output.lineSequence().firstOrNull { it.contains("ttl=", ignoreCase = true) } ?: return null
    val m = Regex("""([=<])\s*(\d+(?:[.,]\d+)?)\s*ms""", RegexOption.IGNORE_CASE).find(reply) ?: return null
    val value = m.groupValues[2].replace(',', '.').toFloatOrNull() ?: return null
    // "time<1ms" on Windows: below the resolution, count it as half a millisecond.
    return if (m.groupValues[1] == "<") value / 2f else value
}

/** Summary of a window of probes. [samples] holds null for lost probes, oldest first. */
data class LatencyStats(
    val last: Float?,
    val avg: Float?,
    val min: Float?,
    val max: Float?,
    /** Mean absolute difference between consecutive replies (RFC 3550 style, unsmoothed). */
    val jitter: Float?,
    /** Lost probes, 0..100 %. */
    val lossPercent: Int,
    val sent: Int,
)

fun latencyStats(samples: List<Float?>): LatencyStats {
    val ok = samples.filterNotNull()
    var diffSum = 0f
    var diffCount = 0
    var prev: Float? = null
    for (s in samples) {
        if (s != null && prev != null) {
            diffSum += abs(s - prev)
            diffCount++
        }
        if (s != null) prev = s
    }
    return LatencyStats(
        last = samples.lastOrNull(),
        avg = if (ok.isEmpty()) null else ok.sum() / ok.size,
        min = ok.minOrNull(),
        max = ok.maxOrNull(),
        jitter = if (diffCount == 0) null else diffSum / diffCount,
        lossPercent = if (samples.isEmpty()) 0 else ((samples.size - ok.size) * 100f / samples.size).roundToInt(),
        sent = samples.size,
    )
}

/** Quality verdict from latency, jitter and loss (thresholds of common VoIP / gaming guidance). */
enum class LatencyGrade { EXCELLENT, GOOD, FAIR, POOR }

fun latencyGrade(s: LatencyStats): LatencyGrade? {
    val avg = s.avg ?: return null
    val jitter = s.jitter ?: 0f
    return when {
        s.lossPercent >= 5 || avg > 150 || jitter > 30 -> LatencyGrade.POOR
        s.lossPercent >= 2 || avg > 80 || jitter > 15 -> LatencyGrade.FAIR
        s.lossPercent > 0 || avg > 30 || jitter > 5 -> LatencyGrade.GOOD
        else -> LatencyGrade.EXCELLENT
    }
}
