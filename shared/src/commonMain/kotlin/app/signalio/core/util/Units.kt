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

import app.signalio.data.prefs.DistanceUnit
import app.signalio.data.prefs.SignalUnit
import app.signalio.data.prefs.SpeedUnit
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round

data class UnitPrefs(
    val signal: SignalUnit = SignalUnit.DBM,
    val distance: DistanceUnit = DistanceUnit.METERS,
    val speed: SpeedUnit = SpeedUnit.MBPS,
)

private fun Double.r1(): String = (round(this * 10.0) / 10.0).toString()

fun UnitPrefs.signal(rssi: Int): String =
    when (signal) {
        SignalUnit.DBM -> "$rssi dBm"
        SignalUnit.PERCENT -> "${Rssi.percent(rssi)}%"
    }

fun UnitPrefs.speedNumber(mbps: Float): String = (if (speed == SpeedUnit.MBYTES) mbps / 8.0 else mbps.toDouble()).r1()

fun UnitPrefs.speedUnit(): String = if (speed == SpeedUnit.MBYTES) "MB/s" else "Mbps"

fun UnitPrefs.speed(mbps: Float): String = if (mbps <= 0f) "-" else speedNumber(mbps) + " " + speedUnit()

fun UnitPrefs.distance(meters: Double): String =
    when (distance) {
        DistanceUnit.METERS -> meters.r1() + " m"
        DistanceUnit.FEET -> (meters * 3.28084).r1() + " ft"
    }

/** Free-space path loss estimate, rough indication only. */
fun estimateDistanceMeters(
    rssi: Int,
    freqMhz: Int,
): Double {
    val exp = (27.55 - 20.0 * log10(freqMhz.toDouble()) + abs(rssi)) / 20.0
    return 10.0.pow(exp)
}

/** Locale-independent fixed decimals (String.format is not available in common code). */
fun fixed(
    v: Float,
    decimals: Int = 1,
): String {
    var p = 1
    repeat(decimals) { p *= 10 }
    val r = kotlin.math.round(kotlin.math.abs(v) * p).toLong()
    val sign = if (v < 0f && r != 0L) "-" else ""
    return if (decimals == 0) "$sign$r" else "$sign${r / p}.${(r % p).toString().padStart(decimals, '0')}"
}
