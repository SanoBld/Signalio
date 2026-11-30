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
package app.signalio.core.util

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private fun Int.p2() = toString().padStart(2, '0')

/** Precise ISO-8601 UTC timestamp, e.g. 2026-11-30T05:11:00.123Z (empty when unknown). */
fun isoUtc(ms: Long): String = if (ms <= 0L) "" else Instant.fromEpochMilliseconds(ms).toString()

fun formatClock(ms: Long): String {
    if (ms <= 0L) return "-"
    val t = Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${t.hour.p2()}:${t.minute.p2()}:${t.second.p2()}"
}

fun formatDateTime(ms: Long): String {
    if (ms <= 0L) return "-"
    val t = Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${t.dayOfMonth.p2()}/${t.monthNumber.p2()} ${t.hour.p2()}:${t.minute.p2()}"
}

fun formatFullDateTime(ms: Long): String {
    if (ms <= 0L) return "-"
    val t = Instant.fromEpochMilliseconds(ms).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${t.year}-${t.monthNumber.p2()}-${t.dayOfMonth.p2()} ${t.hour.p2()}:${t.minute.p2()}:${t.second.p2()}"
}
