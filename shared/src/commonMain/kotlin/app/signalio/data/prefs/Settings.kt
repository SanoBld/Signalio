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
import app.signalio.core.model.WifiNetwork
import app.signalio.data.map.MapStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class ThemeMode(val label: String) { SYSTEM("System default"), LIGHT("Light"), DARK("Dark") }
enum class ThemePaletteStyle(val label: String) {
    TONAL_SPOT("Tonal spot"),
    VIBRANT("Vibrant"),
    EXPRESSIVE("Expressive"),
    RAINBOW("Rainbow"),
    FRUIT_SALAD("Fruit salad"),
    MONOCHROME("Monochrome"),
    NEUTRAL("Neutral"),
    CONTENT("Content"),
}
enum class FontOption(val label: String) { SYSTEM("System default"), INTER("Inter"), FLEX("Flex"), MAPLE_MONO("Maple Mono") }
enum class NetworkSort { SIGNAL_DESC, SIGNAL_ASC, NAME, CHANNEL, BAND }
enum class AppLanguage { SYSTEM, ENGLISH, FRENCH }
enum class SignalUnit(val label: String) { DBM("dBm"), PERCENT("Percent") }
enum class DistanceUnit(val label: String) { METERS("Meters"), FEET("Feet") }
enum class SpeedUnit(val label: String) { MBPS("Megabits per second (Mbps)"), MBYTES("Megabytes per second (MB/s)") }

enum class Accent(val label: String, val argb: Long) {
    TEAL("Teal", 0xFF14B8A6),
    OCEAN("Ocean", 0xFF2D7FF9),
    INDIGO("Indigo", 0xFF5A64E8),
    VIOLET("Violet", 0xFF8B5CF6),
    ROSE("Rose", 0xFFEC4899),
    CORAL("Coral", 0xFFFF6B5E),
    ORANGE("Orange", 0xFFFF8A1F),
    SUN("Sun", 0xFFF5B800),
    LIME("Lime", 0xFF84CC16),
    FOREST("Forest", 0xFF2E9E5B),
    MINT("Mint", 0xFF34D3A0),
    SLATE("Slate", 0xFF64748B),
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

fun favoriteKey(n: WifiNetwork): String = n.ssid.ifBlank { n.bssid }

class AppSettings(val store: KeyValueStore = MemoryStore()) {
    private inline fun <reified E : Enum<E>> enumPref(key: String, default: E) =
        Pref(store, key, default, { n -> enumValues<E>().firstOrNull { it.name == n } }, { it.name })

    private fun boolPref(key: String, default: Boolean) = Pref(store, key, default, { it.toBooleanStrictOrNull() }, { it.toString() })
    private fun intPref(key: String, default: Int) = Pref(store, key, default, { it.toIntOrNull() }, { it.toString() })
    private fun stringPref(key: String, default: String) = Pref(store, key, default, { it }, { it })

    val themeMode = enumPref("theme_mode", ThemeMode.SYSTEM)
    val themeStyle = enumPref("theme_style", ThemePaletteStyle.TONAL_SPOT)
    val dynamicColor = boolPref("dynamic_color", true)
    val pureBlack = boolPref("pure_black", false)
    val accent = enumPref("accent", Accent.TEAL)
    val font = enumPref("font", FontOption.SYSTEM)
    val language = enumPref("language", AppLanguage.SYSTEM)
    val countryCode = stringPref("country_code", "FR")
    val signalUnit = enumPref("unit_signal", SignalUnit.DBM)
    val distanceUnit = enumPref("unit_distance", DistanceUnit.METERS)
    val speedUnit = enumPref("unit_speed", SpeedUnit.MBPS)
    val scanIntervalSec = intPref("scan_interval", 4)
    val showHidden = boolPref("show_hidden", true)
    val historySize = intPref("history_size", 120)
    val defaultBand = enumPref("default_band", WifiBand.GHZ_2_4)
    val reduceMotion = boolPref("reduce_motion", false)
    val networkSort = enumPref("network_sort", NetworkSort.SIGNAL_DESC)
    val alertEnabled = boolPref("alert_enabled", false)
    val alertThreshold = intPref("alert_threshold", -75)
    val compactCards = boolPref("compact_cards", false)
    val showVendor = boolPref("show_vendor", true)
    val saveSpeedHistory = boolPref("save_speed_history", true)
    val mapStyle = enumPref("map_style", MapStyle.OFF)
    val speedServer = stringPref("speed_server", "cloudflare")
    val speedDuration = intPref("speed_duration", 8)
    val customDownloadUrl = stringPref("custom_download_url", "")
    val customUploadUrl = stringPref("custom_upload_url", "")
    val favorites = Pref<Set<String>>(
        store, "favorites", emptySet(),
        { runCatching { Json.decodeFromString<Set<String>>(it) }.getOrNull() },
        { Json.encodeToString(it) },
    )

    val speedHistory = Pref<List<app.signalio.data.speedtest.SpeedResult>>(
        store, "speed_history", emptyList(),
        { runCatching { Json.decodeFromString<List<app.signalio.data.speedtest.SpeedResult>>(it) }.getOrNull() },
        { Json.encodeToString(it) },
    )

    fun isFavorite(n: WifiNetwork) = favoriteKey(n) in favorites.value

    fun toggleFavorite(n: WifiNetwork) {
        val k = favoriteKey(n)
        favorites.value = if (k in favorites.value) favorites.value - k else favorites.value + k
    }

    fun resetAll() {
        reduceMotion.reset(); alertEnabled.reset(); alertThreshold.reset(); networkSort.reset(); compactCards.reset(); showVendor.reset(); saveSpeedHistory.reset(); mapStyle.reset()
        themeMode.reset(); language.reset(); themeStyle.reset(); dynamicColor.reset(); pureBlack.reset(); accent.reset(); font.reset()
        signalUnit.reset(); distanceUnit.reset(); speedUnit.reset()
        scanIntervalSec.reset(); showHidden.reset(); historySize.reset(); defaultBand.reset(); countryCode.reset()
        speedServer.reset(); speedDuration.reset(); customDownloadUrl.reset(); customUploadUrl.reset()
    }
}
