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
package app.signalio.data.device

/** Sections of the "My device" page. */
enum class DeviceSectionKind { SYSTEM, PROCESSOR, GRAPHICS, MEMORY, STORAGE, DISPLAY, BATTERY, NETWORK }

/** Known labels; a [DeviceItem] can also carry a free-form name (disk, network adapter…). */
enum class DeviceField {
    DEVICE,
    MANUFACTURER,
    MODEL,
    OS,
    OS_VERSION,
    ARCHITECTURE,
    KERNEL,
    HOSTNAME,
    SECURITY_PATCH,
    BOARD,
    BIOS,
    CPU,
    CORES,
    THREADS,
    MAX_FREQ,
    SOC,
    GPU,
    DRIVER,
    RAM_TOTAL,
    RAM_FREE,
    RESOLUTION,
    REFRESH_RATE,
    DENSITY,
    BATTERY_LEVEL,
    BATTERY_STATE,
    BATTERY_TEMP,
    BATTERY_TECH,
    WIFI_STANDARDS,
    WIFI_BANDS,
    WIFI_CURRENT,
    WIFI_LINK,
    WIFI_FEATURES,
    CELLULAR,
}

data class DeviceItem(
    val field: DeviceField? = null,
    val name: String? = null,
    val value: String,
)

data class DeviceSection(
    val kind: DeviceSectionKind,
    val items: List<DeviceItem>,
)

/** A network adapter (Ethernet, Wi-Fi, other) and its properties. */
data class NetworkAdapter(
    val name: String,
    val description: String = "",
    val type: AdapterType = AdapterType.OTHER,
    val connected: Boolean = false,
    val speed: String = "",
    val mac: String = "",
    val addresses: List<String> = emptyList(),
    val driver: String = "",
    val extra: List<String> = emptyList(),
)

enum class AdapterType { ETHERNET, WIFI, CELLULAR, BLUETOOTH, OTHER }

data class DeviceInfo(
    val sections: List<DeviceSection>,
    val adapters: List<NetworkAdapter>,
) {
    /** Plain-text summary, for the "Copy" button. */
    fun toPlainText(
        label: (DeviceSection) -> String,
        itemLabel: (DeviceItem) -> String,
        adapterType: (AdapterType) -> String,
        state: (Boolean) -> String,
    ): String =
        buildString {
            sections.filter { it.items.isNotEmpty() }.forEach { s ->
                appendLine("[${label(s)}]")
                s.items.forEach { appendLine("${itemLabel(it)}: ${it.value}") }
                appendLine()
            }
            if (adapters.isNotEmpty()) {
                appendLine("[Network]")
                adapters.forEach { a ->
                    appendLine("${a.name} (${adapterType(a.type)}, ${state(a.connected)})")
                    if (a.description.isNotBlank() && a.description != a.name) appendLine("  ${a.description}")
                    if (a.speed.isNotBlank()) appendLine("  ${a.speed}")
                    if (a.mac.isNotBlank()) appendLine("  MAC ${a.mac}")
                    a.addresses.forEach { appendLine("  $it") }
                    a.extra.forEach { appendLine("  $it") }
                }
            }
        }.trim()
}

/** Blocking collection: call it from `Dispatchers.Default` / IO. Never throws. */
expect fun collectDeviceInfo(): DeviceInfo

internal fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "—"
    val gib = bytes / 1_073_741_824.0
    return if (gib >= 1) "${fmt1(gib)} GB" else "${fmt1(bytes / 1_048_576.0)} MB"
}

internal fun fmt1(v: Double): String {
    val r = kotlin.math.round(v * 10).toLong()
    return "${r / 10}.${r % 10}"
}

internal fun formatMbps(mbps: Long): String =
    if (mbps <=
        0
    ) {
        ""
    } else if (mbps >= 1000 &&
        mbps % 1000 == 0L
    ) {
        "${mbps / 1000} Gbps"
    } else if (mbps >=
        1000
    ) {
        "${fmt1(mbps / 1000.0)} Gbps"
    } else {
        "$mbps Mbps"
    }

/** Marketing name of an 802.11 standard (e.g. "ax" -> "Wi-Fi 6 (ax)"). */
internal fun wifiStandardName(tok: String): String? =
    when (tok.lowercase().removePrefix("802.11")) {
        "a", "b", "g" -> "802.11${tok.lowercase().removePrefix("802.11")}"
        "n" -> "Wi-Fi 4 (n)"
        "ac" -> "Wi-Fi 5 (ac)"
        "ax" -> "Wi-Fi 6 (ax)"
        "be" -> "Wi-Fi 7 (be)"
        "ad" -> "WiGig (ad)"
        else -> null
    }
