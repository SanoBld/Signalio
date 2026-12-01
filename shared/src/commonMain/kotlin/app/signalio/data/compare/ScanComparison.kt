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
package app.signalio.data.compare

import app.signalio.core.model.ScanSnapshot
import app.signalio.core.model.WifiBand
import app.signalio.data.prefs.KeyValueStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.abs
import kotlin.math.roundToInt

/** One access point, its RSSI averaged over a few scans (a single scan is too noisy to compare). */
@Serializable
data class ApReading(
    val bssid: String,
    val ssid: String,
    val channel: Int,
    val band: WifiBand,
    val rssi: Int,
)

/** Saved "before" picture, kept across restarts so a change can be checked later. */
@Serializable
data class ScanReference(
    val takenAtMs: Long,
    val readings: List<ApReading>,
    val connectedBssid: String? = null,
)

enum class CompareStatus { BOTH, NEW, GONE }

data class CompareRow(
    val bssid: String,
    val ssid: String,
    val channel: Int,
    val band: WifiBand,
    val before: Int?,
    val after: Int?,
    val status: CompareStatus,
) {
    /** after - before, in dB; positive means a stronger signal now. */
    val delta: Int? get() = if (before != null && after != null) after - before else null
}

data class CompareSummary(
    val rows: List<CompareRow>,
    val common: Int,
    val added: Int,
    val removed: Int,
    /** Mean change over networks seen in both scans. */
    val meanDelta: Float?,
    /** Change of the network the device is connected to now (or was connected to before). */
    val connected: CompareRow?,
)

/** Averages each access point over the given scans (the most recent ones). */
fun averageReadings(scans: List<ScanSnapshot>): List<ApReading> {
    val sums = LinkedHashMap<String, Pair<ApReading, IntArray>>()
    for (s in scans) {
        for (n in s.networks) {
            val key = n.bssid.lowercase()
            val e = sums.getOrPut(key) { ApReading(n.bssid, n.ssid, n.channel, n.band, 0) to intArrayOf(0, 0) }
            e.second[0] += n.rssi
            e.second[1]++
        }
    }
    return sums.values.map { (r, acc) -> r.copy(rssi = (acc[0].toFloat() / acc[1]).roundToInt()) }
}

fun compareScans(
    before: ScanReference,
    after: List<ApReading>,
    connectedBssid: String?,
): CompareSummary {
    val old = before.readings.associateBy { it.bssid.lowercase() }
    val now = after.associateBy { it.bssid.lowercase() }
    val rows =
        (old.keys + now.keys)
            .map { k ->
                val a = old[k]
                val b = now[k]
                val ref = b ?: a!!
                CompareRow(
                    bssid = ref.bssid,
                    ssid = ref.ssid,
                    channel = ref.channel,
                    band = ref.band,
                    before = a?.rssi,
                    after = b?.rssi,
                    status =
                        when {
                            a != null && b != null -> CompareStatus.BOTH
                            b != null -> CompareStatus.NEW
                            else -> CompareStatus.GONE
                        },
                )
            }.sortedWith(
                compareByDescending<CompareRow> {
                    abs(
                        it.delta ?: 0,
                    )
                }.thenByDescending { it.after ?: it.before ?: -200 },
            )
    val common = rows.filter { it.status == CompareStatus.BOTH }
    val mine = (connectedBssid ?: before.connectedBssid)?.lowercase()
    return CompareSummary(
        rows = rows,
        common = common.size,
        added = rows.count { it.status == CompareStatus.NEW },
        removed = rows.count { it.status == CompareStatus.GONE },
        meanDelta = if (common.isEmpty()) null else common.sumOf { it.delta ?: 0 }.toFloat() / common.size,
        connected = mine?.let { b -> rows.firstOrNull { it.bssid.lowercase() == b } },
    )
}

fun compareCsv(s: CompareSummary): String =
    buildString {
        appendLine("ssid,bssid,band,channel,before_dbm,after_dbm,delta_db,status")
        s.rows.forEach { r ->
            val ssid = "\"" + r.ssid.replace("\"", "\"\"") + "\""
            appendLine(
                "$ssid,${r.bssid},${r.band.label},${r.channel},${r.before ?: ""},${r.after ?: ""},${r.delta ?: ""},${r.status.name.lowercase()}",
            )
        }
    }

/** Holds the saved reference scan (persisted as JSON). */
class ComparisonStore(
    private val store: KeyValueStore,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val _reference = MutableStateFlow(load())
    val reference: StateFlow<ScanReference?> = _reference

    fun save(ref: ScanReference) {
        _reference.value = ref
        store.put(KEY, json.encodeToString(ScanReference.serializer(), ref))
    }

    fun clear() {
        _reference.value = null
        store.put(KEY, "")
    }

    private fun load(): ScanReference? =
        store.get(KEY)?.takeIf { it.isNotBlank() }?.let {
            runCatching { json.decodeFromString(ScanReference.serializer(), it) }.getOrNull()
        }

    private companion object {
        const val KEY = "compare_reference"
    }
}
