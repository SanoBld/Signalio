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
package app.signalio.data.prefs

import app.signalio.core.model.WifiBand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode(val label: String) { SYSTEM("System default"), LIGHT("Light"), DARK("Dark") }
enum class SignalUnit(val label: String) { DBM("dBm"), PERCENT("Percent") }
enum class DistanceUnit(val label: String) { METERS("Meters"), FEET("Feet") }
enum class SpeedUnit(val label: String) { MBPS("Megabits per second (Mbps)"), MBYTES("Megabytes per second (MB/s)") }

enum class Accent(val label: String, val argb: Long) {
    TEAL("Teal", 0xFF4FD1C5),
    BLUE("Blue", 0xFF4C8DF6),
    PURPLE("Purple", 0xFF9C6BFF),
    PINK("Pink", 0xFFFF6FA5),
    ORANGE("Orange", 0xFFFF9A3D),
    GREEN("Green", 0xFF7BD66B),
}

/** A persisted setting exposed as a StateFlow. */
class Pref<T>(
    private val store: KeyValueStore,
    private val key: String,
    private val default: T,
    private val decode: (String) -> T?,
    private val encode: (T) -> String,
) {
    private val flow = MutableStateFlow(store.get(key)?.let(decode) ?: default)
    val state: StateFlow<T> = flow
    var value: T
        get() = flow.value
        set(v) {
            flow.value = v
            store.put(key, encode(v))
        }

    fun reset() { value = default }
}

class AppSettings(val store: KeyValueStore = MemoryStore()) {
    private inline fun <reified E : Enum<E>> enumPref(key: String, default: E) =
        Pref(store, key, default, { n -> enumValues<E>().firstOrNull { it.name == n } }, { it.name })

    private fun boolPref(key: String, default: Boolean) = Pref(store, key, default, { it.toBooleanStrictOrNull() }, { it.toString() })
    private fun intPref(key: String, default: Int) = Pref(store, key, default, { it.toIntOrNull() }, { it.toString() })

    val themeMode = enumPref("theme_mode", ThemeMode.SYSTEM)
    val dynamicColor = boolPref("dynamic_color", true)
    val pureBlack = boolPref("pure_black", false)
    val accent = enumPref("accent", Accent.TEAL)
    val signalUnit = enumPref("unit_signal", SignalUnit.DBM)
    val distanceUnit = enumPref("unit_distance", DistanceUnit.METERS)
    val speedUnit = enumPref("unit_speed", SpeedUnit.MBPS)
    val scanIntervalSec = intPref("scan_interval", 4)
    val showHidden = boolPref("show_hidden", true)
    val historySize = intPref("history_size", 120)
    val defaultBand = enumPref("default_band", WifiBand.GHZ_2_4)

    fun resetAll() {
        themeMode.reset(); dynamicColor.reset(); pureBlack.reset(); accent.reset()
        signalUnit.reset(); distanceUnit.reset(); speedUnit.reset()
        scanIntervalSec.reset(); showHidden.reset(); historySize.reset(); defaultBand.reset()
    }
}
