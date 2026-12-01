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
import app.signalio.data.vendor.VendorDb
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ScanRepository(
    private val scanner: WifiScanner,
    private val scope: CoroutineScope,
    private val vendors: VendorDb,
    private val historySize: () -> Int = { 120 },
) {
    private val _latest = MutableStateFlow(ScanSnapshot(emptyList(), 0L))
    val latest: StateFlow<ScanSnapshot> = _latest

    private val _history = MutableStateFlow<List<ScanSnapshot>>(emptyList())
    val history: StateFlow<List<ScanSnapshot>> = _history

    private val _session = MutableStateFlow<List<ScanSnapshot>>(emptyList())

    /** Scans captured while a recording session is active (kept until cleared). */
    val session: StateFlow<List<ScanSnapshot>> = _session
    val recording = MutableStateFlow(false)

    fun toggleRecording() {
        recording.value = !recording.value
    }

    fun clearSession() {
        _session.value = emptyList()
    }

    private val _foreground = MutableStateFlow(true)

    /** False while the app is minimized / not visible: the UI uses it to stop scanning and save battery. */
    val foreground: StateFlow<Boolean> = _foreground

    fun setForeground(visible: Boolean) {
        _foreground.value = visible
    }

    private var job: Job? = null

    fun start(intervalMs: Long = 4_000L) {
        if (job?.isActive == true) return
        job =
            scope.launch {
                vendors.load()
                scanner.scans(intervalMs).catch { }.collect { raw ->
                    val snap =
                        raw.copy(
                            networks =
                                raw.networks.map { n ->
                                    if (n.vendor.isBlank()) n.copy(vendor = vendors.lookup(n.bssid)) else n
                                },
                        )
                    _latest.value = snap
                    if (recording.value) _session.value = _session.value + snap
                    _history.value = (_history.value + snap).takeLast(historySize())
                }
            }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
