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
package app.signalio.data.repository

import app.signalio.core.model.ScanSnapshot
import app.signalio.data.scanner.WifiScanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ScanRepository(private val scanner: WifiScanner, private val scope: CoroutineScope) {
    private val _latest = MutableStateFlow(ScanSnapshot(emptyList(), 0L))
    val latest: StateFlow<ScanSnapshot> = _latest

    private val _history = MutableStateFlow<List<ScanSnapshot>>(emptyList())
    val history: StateFlow<List<ScanSnapshot>> = _history

    private var job: Job? = null

    fun start(intervalMs: Long = 4_000L) {
        if (job?.isActive == true) return
        job = scope.launch {
            scanner.scans(intervalMs).catch { }.collect { snap ->
                _latest.value = snap
                _history.value = (_history.value + snap).takeLast(HISTORY_SIZE)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    private companion object {
        const val HISTORY_SIZE = 120
    }
}
