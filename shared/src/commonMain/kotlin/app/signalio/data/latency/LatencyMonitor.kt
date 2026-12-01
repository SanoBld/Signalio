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

import app.signalio.data.repository.ScanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** What is probed: the router (Wi-Fi link only) and an Internet host (the whole path). */
enum class LatencyTarget { GATEWAY, INTERNET }

data class TargetState(
    val host: String?,
    /** Last [LatencyMonitor.WINDOW] probes, oldest first; null = lost. */
    val samples: List<Float?> = emptyList(),
) {
    val stats: LatencyStats get() = latencyStats(samples)
}

data class LatencyState(
    val running: Boolean = false,
    val targets: Map<LatencyTarget, TargetState> = emptyMap(),
    val startedAtMs: Long = 0L,
)

/**
 * Continuous ping, once per second to the gateway and to the Internet in parallel. It only runs
 * while started and while the app is in the foreground (one tiny packet per target per second).
 */
class LatencyMonitor(
    private val scope: CoroutineScope,
    private val repo: ScanRepository,
    private val pinger: Pinger = createPinger(),
) {
    private val _state = MutableStateFlow(LatencyState())
    val state: StateFlow<LatencyState> = _state

    private var job: Job? = null

    fun toggle() = if (_state.value.running) stop() else start()

    fun start() {
        if (job?.isActive == true) return
        _state.value = LatencyState(running = true, startedAtMs = nowMs())
        job =
            scope.launch {
                var gateway: String? = null
                var gatewayCheckedAt = 0L
                while (isActive) {
                    val tick = nowMs()
                    if (!repo.foreground.value) {
                        delay(INTERVAL_MS)
                        continue
                    }
                    // The gateway changes with the network: look it up again from time to time.
                    if (gateway == null || tick - gatewayCheckedAt > GATEWAY_REFRESH_MS) {
                        gateway = repo.latest.value.connection
                            ?.gateway
                            ?.takeIf { it.isNotBlank() && it != "0.0.0.0" }
                            ?: pinger.defaultGateway()
                        gatewayCheckedAt = tick
                    }
                    val gw = gateway
                    val gwProbe = gw?.let { async { pinger.ping(it, TIMEOUT_MS) } }
                    val netProbe = async { pinger.ping(INTERNET_HOST, TIMEOUT_MS) }
                    val gwResult = gwProbe?.await()
                    val netResult = netProbe.await()
                    val cur = _state.value
                    if (!cur.running) break
                    _state.value =
                        cur.copy(
                            targets =
                                mapOf(
                                    LatencyTarget.GATEWAY to
                                        append(cur.targets[LatencyTarget.GATEWAY], gw, gwResult, probed = gw != null),
                                    LatencyTarget.INTERNET to
                                        append(
                                            cur.targets[LatencyTarget.INTERNET],
                                            INTERNET_HOST,
                                            netResult,
                                            probed = true,
                                        ),
                                ),
                        )
                    delay((INTERVAL_MS - (nowMs() - tick)).coerceAtLeast(100))
                }
            }
    }

    fun stop() {
        job?.cancel()
        job = null
        _state.value = _state.value.copy(running = false)
    }

    fun clear() {
        _state.value = LatencyState(running = _state.value.running, startedAtMs = nowMs())
    }

    private fun append(
        prev: TargetState?,
        host: String?,
        value: Float?,
        probed: Boolean,
    ): TargetState {
        val base = if (prev == null || prev.host != host) TargetState(host) else prev
        if (!probed) return base
        return base.copy(samples = (base.samples + value).takeLast(WINDOW))
    }

    private fun nowMs(): Long =
        kotlin.time.Clock.System
            .now()
            .toEpochMilliseconds()

    companion object {
        const val WINDOW = 120
        const val INTERVAL_MS = 1_000L
        const val TIMEOUT_MS = 1_000
        const val GATEWAY_REFRESH_MS = 60_000L

        /** Cloudflare's public resolver: anycast, close to everyone, answers ping. */
        const val INTERNET_HOST = "1.1.1.1"
    }
}
