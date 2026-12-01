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
package app.signalio.data.journal

import app.signalio.core.model.ScanSnapshot
import app.signalio.data.repository.ScanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class JournalKind { CONNECTED, DISCONNECTED, ROAMED, CHANNEL_CHANGED, SIGNAL_LOW, SIGNAL_OK }

data class JournalEvent(
    val atMs: Long,
    val kind: JournalKind,
    val ssid: String,
    val bssid: String = "",
    /** Previous access point (roaming) or previous channel (channel change), as text. */
    val from: String = "",
    val rssi: Int? = null,
    val channel: Int? = null,
)

/**
 * Turns successive scans into connection events: connections, disconnections, roaming between access
 * points, channel changes and the signal crossing a threshold. Pure: easy to test.
 */
class JournalDetector(
    private val threshold: () -> Int,
) {
    private var lastSsid: String? = null
    private var lastBssid: String? = null
    private var lastChannel: Int? = null
    private var low = false

    fun next(s: ScanSnapshot): List<JournalEvent> {
        val c = s.connection?.takeIf { it.ssid.isNotBlank() || it.bssid.isNotBlank() }
        val at = s.timestampMs
        val out = ArrayList<JournalEvent>(2)
        if (c == null) {
            if (lastSsid != null ||
                lastBssid != null
            ) {
                out +=
                    JournalEvent(at, JournalKind.DISCONNECTED, lastSsid.orEmpty(), lastBssid.orEmpty())
            }
            lastSsid = null
            lastBssid = null
            lastChannel = null
            low = false
            return out
        }
        val bssid = c.bssid.lowercase()
        val channel = c.channel
        when {
            lastBssid == null && lastSsid == null ->
                out +=
                    JournalEvent(at, JournalKind.CONNECTED, c.ssid, c.bssid, rssi = c.rssi, channel = channel)
            c.ssid != lastSsid -> {
                out += JournalEvent(at, JournalKind.DISCONNECTED, lastSsid.orEmpty(), lastBssid.orEmpty())
                out += JournalEvent(at, JournalKind.CONNECTED, c.ssid, c.bssid, rssi = c.rssi, channel = channel)
            }
            bssid.isNotBlank() && bssid != lastBssid ->
                out +=
                    JournalEvent(
                        at,
                        JournalKind.ROAMED,
                        c.ssid,
                        c.bssid,
                        from = lastBssid.orEmpty(),
                        rssi = c.rssi,
                        channel = channel,
                    )
            channel != null && lastChannel != null && channel != lastChannel ->
                out +=
                    JournalEvent(
                        at,
                        JournalKind.CHANNEL_CHANGED,
                        c.ssid,
                        c.bssid,
                        from = lastChannel.toString(),
                        rssi = c.rssi,
                        channel = channel,
                    )
        }
        // Hysteresis of 3 dB so a signal hovering around the threshold does not flood the journal.
        val rssi = c.rssi
        if (rssi != null) {
            val thr = threshold()
            if (!low && rssi < thr) {
                low = true
                out += JournalEvent(at, JournalKind.SIGNAL_LOW, c.ssid, c.bssid, rssi = rssi, channel = channel)
            } else if (low && rssi >= thr + 3) {
                low = false
                out += JournalEvent(at, JournalKind.SIGNAL_OK, c.ssid, c.bssid, rssi = rssi, channel = channel)
            }
        }
        lastSsid = c.ssid
        if (bssid.isNotBlank()) lastBssid = bssid
        if (channel != null) lastChannel = channel
        return out
    }
}

/** Keeps the latest [MAX] connection events for this session (newest first). */
class ConnectionJournal(
    repo: ScanRepository,
    scope: CoroutineScope,
    threshold: () -> Int,
) {
    private val detector = JournalDetector(threshold)
    private val _events = MutableStateFlow<List<JournalEvent>>(emptyList())
    val events: StateFlow<List<JournalEvent>> = _events

    init {
        scope.launch {
            repo.latest.collect { snap ->
                if (snap.timestampMs <= 0L) return@collect
                val new = detector.next(snap)
                if (new.isNotEmpty()) _events.value = (new.reversed() + _events.value).take(MAX)
            }
        }
    }

    fun clear() {
        _events.value = emptyList()
    }

    private companion object {
        const val MAX = 500
    }
}

fun journalCsv(
    events: List<JournalEvent>,
    iso: (Long) -> String,
): String =
    buildString {
        appendLine("time_utc,event,ssid,bssid,from,rssi_dbm,channel")
        events.forEach { e ->
            val ssid = "\"" + e.ssid.replace("\"", "\"\"") + "\""
            appendLine(
                "${iso(
                    e.atMs,
                )},${e.kind.name.lowercase()},$ssid,${e.bssid},${e.from},${e.rssi ?: ""},${e.channel ?: ""}",
            )
        }
    }
