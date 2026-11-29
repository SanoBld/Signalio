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

import app.signalio.data.prefs.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SpeedTestState(
    private val engine: SpeedTest,
    private val scope: CoroutineScope,
    private val settings: AppSettings,
) {
    private val _state = MutableStateFlow(SpeedState())
    val state: StateFlow<SpeedState> = _state
    private var job: Job? = null

    fun currentServer(): SpeedServer {
        val id = settings.speedServer.value
        if (id == "custom") {
            return SpeedServer(
                "custom", "Custom server", "", settings.customDownloadUrl.value.trim(),
                settings.customUploadUrl.value.trim().ifBlank { null },
            )
        }
        return SpeedServers.builtIn.firstOrNull { it.id == id } ?: SpeedServers.default
    }

    fun start() {
        job?.cancel()
        _state.value = SpeedState(SpeedPhase.PING)
        val server = currentServer()
        job = scope.launch {
            engine.run(server, settings.speedDuration.value).collect { st ->
                _state.value = st
                if (st.phase == SpeedPhase.DONE && st.error == null && st.downMbps > 0f && settings.saveSpeedHistory.value) {
                    val r = SpeedResult(st.finishedAtMs, server.name, st.pingMs ?: 0, st.jitterMs ?: 0, st.downMbps, st.upMbps)
                    settings.speedHistory.value = (listOf(r) + settings.speedHistory.value).take(20)
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        _state.value = _state.value.copy(phase = SpeedPhase.DONE)
    }
}
