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

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.hardware.display.DisplayManager
import android.view.Display
import org.koin.core.context.GlobalContext
import java.io.File
import java.net.NetworkInterface

private inline fun <T> safe(default: T, block: () -> T): T = try { block() } catch (_: Throwable) { default }

actual fun collectDeviceInfo(): DeviceInfo {
    val ctx: Context = safe(null) { GlobalContext.get().get<Context>() }
        ?: return DeviceInfo(emptyList(), emptyList())
    val sections = listOf(system(), processor(), memory(ctx), storage(), display(ctx), battery(ctx), wifiCaps(ctx))
        .filter { it.items.isNotEmpty() }
    return DeviceInfo(sections, adapters(ctx))
}

private fun system() = DeviceSection(
    DeviceSectionKind.SYSTEM,
    buildList {
        add(DeviceItem(DeviceField.DEVICE, value = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"))
        add(DeviceItem(DeviceField.MODEL, value = "${Build.DEVICE} (${Build.BOARD})"))
        add(DeviceItem(DeviceField.OS, value = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"))
        safe("") { Build.VERSION.SECURITY_PATCH }.takeIf { it.isNotBlank() }?.let { add(DeviceItem(DeviceField.SECURITY_PATCH, value = it)) }
        add(DeviceItem(DeviceField.ARCHITECTURE, value = Build.SUPPORTED_ABIS.joinToString(", ")))
        safe("") { System.getProperty("os.version").orEmpty() }.takeIf { it.isNotBlank() }?.let { add(DeviceItem(DeviceField.KERNEL, value = it)) }
    },
)

private fun processor(): DeviceSection {
    val cores = Runtime.getRuntime().availableProcessors()
    val items = mutableListOf<DeviceItem>()
    val soc = if (Build.VERSION.SDK_INT >= 31) listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL).filter { it.isNotBlank() && it != Build.UNKNOWN }.joinToString(" ") else ""
    val hw = safe("") {
        File("/proc/cpuinfo").readLines().firstOrNull { it.startsWith("Hardware") }?.substringAfter(":")?.trim().orEmpty()
    }
    (soc.ifBlank { hw.ifBlank { Build.HARDWARE } }).let { items += DeviceItem(DeviceField.SOC, value = it) }
    items += DeviceItem(DeviceField.CORES, value = cores.toString())
    val maxKhz = safe(0L) {
        (0 until cores).maxOf { File("/sys/devices/system/cpu/cpu$it/cpufreq/cpuinfo_max_freq").readText().trim().toLong() }
    }
    if (maxKhz > 0) items += DeviceItem(DeviceField.MAX_FREQ, value = "${fmt1(maxKhz / 1_000_000.0)} GHz")
    return DeviceSection(DeviceSectionKind.PROCESSOR, items)
}

private fun memory(ctx: Context): DeviceSection {
    val mi = ActivityManager.MemoryInfo()
    safe(Unit) { (ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mi) }
    return DeviceSection(
        DeviceSectionKind.MEMORY,
        if (mi.totalMem > 0) listOf(DeviceItem(DeviceField.RAM_TOTAL, value = formatBytes(mi.totalMem)), DeviceItem(DeviceField.RAM_FREE, value = formatBytes(mi.availMem))) else emptyList(),
    )
}

private fun storage(): DeviceSection = DeviceSection(
    DeviceSectionKind.STORAGE,
    safe(emptyList()) {
        val st = StatFs(Environment.getDataDirectory().path)
        listOf(DeviceItem(name = "/data", value = "${formatBytes(st.availableBytes)} / ${formatBytes(st.totalBytes)}"))
    },
)

private fun display(ctx: Context): DeviceSection = DeviceSection(
    DeviceSectionKind.DISPLAY,
    safe(emptyList()) {
        val m = ctx.resources.displayMetrics
        val hz = (ctx.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager).getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate
        buildList {
            add(DeviceItem(DeviceField.RESOLUTION, value = "${m.widthPixels} × ${m.heightPixels}"))
            if (hz != null) add(DeviceItem(DeviceField.REFRESH_RATE, value = "${kotlin.math.round(hz).toInt()} Hz"))
            add(DeviceItem(DeviceField.DENSITY, value = "${m.densityDpi} dpi"))
        }
    },
)

private fun battery(ctx: Context): DeviceSection = DeviceSection(
    DeviceSectionKind.BATTERY,
    safe(emptyList()) {
        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return@safe emptyList()
        if (!i.getBooleanExtra(BatteryManager.EXTRA_PRESENT, true)) return@safe emptyList()
        val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) * 100 / i.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val charging = when (i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_DISCHARGING, BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Discharging"
            else -> ""
        }
        buildList {
            add(DeviceItem(DeviceField.BATTERY_LEVEL, value = "$level %"))
            if (charging.isNotEmpty()) add(DeviceItem(DeviceField.BATTERY_STATE, value = charging))
            val temp = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            if (temp != Int.MIN_VALUE) add(DeviceItem(DeviceField.BATTERY_TEMP, value = "${fmt1(temp / 10.0)} °C"))
            i.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() }?.let { add(DeviceItem(DeviceField.BATTERY_TECH, value = it)) }
        }
    },
)

/** Normes et bandes Wi-Fi que la puce de l'appareil sait gérer (API 30+). */
private fun wifiCaps(ctx: Context): DeviceSection = DeviceSection(
    DeviceSectionKind.NETWORK,
    safe(emptyList()) {
        if (Build.VERSION.SDK_INT < 30) return@safe emptyList()
        val wm = ctx.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val std = buildList {
            if (wm.isWifiStandardSupported(ScanResultStd.LEGACY)) add("802.11a/b/g")
            if (wm.isWifiStandardSupported(ScanResultStd.N)) add("Wi-Fi 4 (n)")
            if (wm.isWifiStandardSupported(ScanResultStd.AC)) add("Wi-Fi 5 (ac)")
            if (wm.isWifiStandardSupported(ScanResultStd.AX)) add("Wi-Fi 6 (ax)")
            if (Build.VERSION.SDK_INT >= 33 && wm.isWifiStandardSupported(ScanResultStd.BE)) add("Wi-Fi 7 (be)")
        }
        val bands = buildList {
            add("2.4 GHz")
            if (wm.is5GHzBandSupported) add("5 GHz")
            if (wm.is6GHzBandSupported) add("6 GHz")
        }
        buildList {
            if (std.isNotEmpty()) add(DeviceItem(DeviceField.WIFI_STANDARDS, value = std.joinToString(", ")))
            add(DeviceItem(DeviceField.WIFI_BANDS, value = bands.joinToString(", ")))
        }
    },
)

// Constantes ScanResult.WIFI_STANDARD_* (évite d'importer android.net.wifi.ScanResult partout).
private object ScanResultStd {
    const val LEGACY = 1; const val N = 4; const val AC = 5; const val AX = 6; const val BE = 8
}

private fun adapters(ctx: Context): List<NetworkAdapter> = safe(emptyList()) {
    val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    // interface -> transport/débit annoncé par le système pour les réseaux actifs
    val live = HashMap<String, Pair<NetworkCapabilities?, List<String>>>()
    @Suppress("DEPRECATION")
    cm.allNetworks.forEach { n ->
        val lp = cm.getLinkProperties(n) ?: return@forEach
        val name = lp.interfaceName ?: return@forEach
        live[name] = cm.getNetworkCapabilities(n) to lp.linkAddresses.mapNotNull { it.address.hostAddress?.substringBefore('%') }
    }
    NetworkInterface.getNetworkInterfaces().asSequence()
        .filter { !it.isLoopback && (it.name in live || it.name.startsWith("eth") || it.name.startsWith("wlan") || it.name.startsWith("rmnet")) }
        .map { ni ->
            val caps = live[ni.name]?.first
            val type = when {
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true || ni.name.startsWith("eth") -> AdapterType.ETHERNET
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true || ni.name.startsWith("wlan") -> AdapterType.WIFI
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true || ni.name.startsWith("rmnet") -> AdapterType.CELLULAR
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) == true -> AdapterType.BLUETOOTH
                else -> AdapterType.OTHER
            }
            val down = caps?.linkDownstreamBandwidthKbps?.div(1000L) ?: 0L
            val up = caps?.linkUpstreamBandwidthKbps?.div(1000L) ?: 0L
            NetworkAdapter(
                name = ni.name,
                type = type,
                connected = ni.isUp && live.containsKey(ni.name),
                speed = if (down > 0) "↓ ${formatMbps(down)}  ↑ ${formatMbps(up)}" else "",
                mac = safe("") { ni.hardwareAddress?.joinToString(":") { "%02X".format(it) }.orEmpty() },
                addresses = (live[ni.name]?.second ?: ni.inetAddresses.asSequence().mapNotNull { it.hostAddress?.substringBefore('%') }.toList()),
                extra = listOfNotNull(safe(0) { ni.mtu }.takeIf { it > 0 }?.let { "MTU $it" }),
            )
        }
        .sortedWith(compareBy({ !it.connected }, { it.type.ordinal }))
        .toList()
}
