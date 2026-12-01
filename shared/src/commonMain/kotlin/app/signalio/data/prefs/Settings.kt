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

enum class ThemeMode(
    val label: String,
) {
    SYSTEM("System default"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class ThemePaletteStyle(
    val label: String,
) {
    TONAL_SPOT("Tonal spot"),
    VIBRANT("Vibrant"),
    EXPRESSIVE("Expressive"),
    RAINBOW("Rainbow"),
    FRUIT_SALAD("Fruit salad"),
    MONOCHROME("Monochrome"),
    NEUTRAL("Neutral"),
    CONTENT("Content"),
}

enum class FontOption(
    val label: String,
) {
    SYSTEM("System default"),
    INTER("Inter"),
    FLEX("Flex"),
    MAPLE_MONO("Maple Mono"),
}

enum class NetworkSort { SIGNAL_DESC, SIGNAL_ASC, NAME, CHANNEL, BAND }

enum class AppLanguage { SYSTEM, ENGLISH, FRENCH, SPANISH, PORTUGUESE, CHINESE, HINDI, ARABIC }

enum class SignalUnit(
    val label: String,
) {
    DBM("dBm"),
    PERCENT("Percent"),
}

enum class DistanceUnit(
    val label: String,
) {
    METERS("Meters"),
    FEET("Feet"),
}

enum class SpeedUnit(
    val label: String,
) {
    MBPS("Megabits per second (Mbps)"),
    MBYTES("Megabytes per second (MB/s)"),
}

enum class Accent(
    val label: String,
    val argb: Long,
) {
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

    fun reset() {
        value = default
    }

    /** Re-reads the persisted value (after a backup import). */
    fun reloadFromStore() {
        flow.value = store.get(key)?.let(decode) ?: default
    }
}

@kotlinx.serialization.Serializable
data class BackupFile(
    val version: Int,
    val data: Map<String, String>,
    val app: String = "signalio",
)

fun favoriteKey(n: WifiNetwork): String = n.ssid.ifBlank { n.bssid }

class AppSettings(
    val store: KeyValueStore = MemoryStore(),
) {
    private inline fun <reified E : Enum<E>> enumPref(
        key: String,
        default: E,
    ) = Pref(store, key, default, { n -> enumValues<E>().firstOrNull { it.name == n } }, { it.name })

    private fun boolPref(
        key: String,
        default: Boolean,
    ) = Pref(store, key, default, {
        it.toBooleanStrictOrNull()
    }, { it.toString() })

    private fun intPref(
        key: String,
        default: Int,
    ) = Pref(store, key, default, { it.toIntOrNull() }, { it.toString() })

    private fun stringPref(
        key: String,
        default: String,
    ) = Pref(store, key, default, { it }, { it })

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

    /** Refresh interval in seconds; 0 means "instant" (back-to-back scans, limited by the platform). */
    val scanIntervalSec = intPref("scan_interval", 4)

    /** Stop scanning while the app is minimized or in the background (saves battery). */
    val pauseInBackground = boolPref("pause_in_background", true)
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

    /** Look for a new Signalio release at launch (then twice a day while the app stays open). */
    val updateAutoCheck = boolPref("update_auto_check", true)

    /** Also offer pre-releases (beta builds). */
    val updatePrereleases = boolPref("update_prereleases", false)

    /** Show a system notification (Android notification, desktop toast) when a new version is found. */
    val updateNotify = boolPref("update_notify", true)

    /** Version the user chose to skip: no banner or notification for it. */
    val updateSkipped = stringPref("update_skipped", "")

    /** Last version a system notification was shown for, so each release notifies once. */
    val updateNotified = stringPref("update_notified", "")

    /** Epoch millis of the last successful check. */
    val updateLastCheck = Pref(store, "update_last_check", 0L, { it.toLongOrNull() }, { it.toString() })
    val favorites =
        Pref<Set<String>>(
            store,
            "favorites",
            emptySet(),
            { runCatching { Json.decodeFromString<Set<String>>(it) }.getOrNull() },
            { Json.encodeToString(it) },
        )

    val speedHistory =
        Pref<List<app.signalio.data.speedtest.SpeedResult>>(
            store,
            "speed_history",
            emptyList(),
            { runCatching { Json.decodeFromString<List<app.signalio.data.speedtest.SpeedResult>>(it) }.getOrNull() },
            { Json.encodeToString(it) },
        )

    fun isFavorite(n: WifiNetwork) = favoriteKey(n) in favorites.value

    fun toggleFavorite(n: WifiNetwork) {
        val k = favoriteKey(n)
        favorites.value = if (k in favorites.value) favorites.value - k else favorites.value + k
    }

    /** Backup of every stored setting as JSON. Speed history is optional (can be large). */
    fun exportBackup(includeHistory: Boolean): String {
        val data = store.all().filterKeys { (includeHistory || it != "speed_history") && it != "compare_reference" }
        return Json { prettyPrint = true }.encodeToString(
            BackupFile(1, data.toSortedMap()),
        )
    }

    /** Restores a backup produced by [exportBackup]. Returns the number of restored keys, or -1 if invalid. */
    fun importBackup(json: String): Int {
        val file =
            runCatching { Json { ignoreUnknownKeys = true }.decodeFromString<BackupFile>(json) }.getOrNull()
                ?: return -1
        if (file.app != "signalio") return -1
        val known = knownKeys()
        val valid = file.data.filterKeys { it in known }
        valid.forEach { (k, v) -> store.put(k, v) }
        reloadFrom(valid)
        return valid.size
    }

    private fun knownKeys() =
        setOf(
            "theme_mode",
            "theme_style",
            "dynamic_color",
            "pure_black",
            "accent",
            "font",
            "language",
            "country_code",
            "unit_signal",
            "unit_distance",
            "unit_speed",
            "scan_interval",
            "show_hidden",
            "history_size",
            "default_band",
            "reduce_motion",
            "network_sort",
            "alert_enabled",
            "alert_threshold",
            "compact_cards",
            "show_vendor",
            "save_speed_history",
            "pause_in_background",
            "map_style",
            "speed_server",
            "speed_duration",
            "custom_download_url",
            "custom_upload_url",
            "update_auto_check",
            "update_prereleases",
            "update_notify",
            "favorites",
            "speed_history",
        )

    private fun reloadFrom(d: Map<String, String>) {
        fun <T> Pref<T>.load(key: String) {
            d[key]?.let { reloadFromStore() }
        }
        themeMode.load("theme_mode")
        themeStyle.load("theme_style")
        dynamicColor.load("dynamic_color")
        pureBlack.load("pure_black")
        accent.load("accent")
        font.load("font")
        language.load("language")
        countryCode.load("country_code")
        signalUnit.load("unit_signal")
        distanceUnit.load("unit_distance")
        speedUnit.load("unit_speed")
        scanIntervalSec.load("scan_interval")
        pauseInBackground.load("pause_in_background")
        showHidden.load("show_hidden")
        historySize.load("history_size")
        defaultBand.load("default_band")
        reduceMotion.load("reduce_motion")
        networkSort.load("network_sort")
        alertEnabled.load("alert_enabled")
        alertThreshold.load("alert_threshold")
        compactCards.load("compact_cards")
        showVendor.load("show_vendor")
        saveSpeedHistory.load("save_speed_history")
        mapStyle.load("map_style")
        speedServer.load("speed_server")
        speedDuration.load("speed_duration")
        customDownloadUrl.load("custom_download_url")
        customUploadUrl.load("custom_upload_url")
        updateAutoCheck.load("update_auto_check")
        updatePrereleases.load("update_prereleases")
        updateNotify.load("update_notify")
        favorites.load("favorites")
        speedHistory.load("speed_history")
    }

    fun resetAll() {
        reduceMotion.reset()
        alertEnabled.reset()
        alertThreshold.reset()
        networkSort.reset()
        compactCards.reset()
        showVendor.reset()
        saveSpeedHistory.reset()
        mapStyle.reset()
        themeMode.reset()
        language.reset()
        themeStyle.reset()
        dynamicColor.reset()
        pureBlack.reset()
        accent.reset()
        font.reset()
        signalUnit.reset()
        distanceUnit.reset()
        speedUnit.reset()
        scanIntervalSec.reset()
        pauseInBackground.reset()
        showHidden.reset()
        historySize.reset()
        defaultBand.reset()
        countryCode.reset()
        speedServer.reset()
        speedDuration.reset()
        customDownloadUrl.reset()
        customUploadUrl.reset()
        updateAutoCheck.reset()
        updatePrereleases.reset()
        updateNotify.reset()
        updateSkipped.reset()
    }
}
