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

import app.signalio.data.scanner.runCommand
import java.io.File
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.NetworkInterface

private inline fun <T> safe(
    default: T,
    block: () -> T,
): T =
    try {
        block()
    } catch (_: Throwable) {
        default
    }

private val os = System.getProperty("os.name").orEmpty().lowercase()
private val isWin = "win" in os
private val isMac = "mac" in os || "darwin" in os

actual fun collectDeviceInfo(): DeviceInfo {
    val sections = mutableListOf<DeviceSection>()
    val adapters = safe(emptyList()) { collectAdapters() }
    sections += safe(DeviceSection(DeviceSectionKind.NETWORK, emptyList())) { wifiCaps() }
    sections += safe(DeviceSection(DeviceSectionKind.SYSTEM, emptyList())) { system() }
    sections += safe(DeviceSection(DeviceSectionKind.PROCESSOR, emptyList())) { processor() }
    sections += safe(DeviceSection(DeviceSectionKind.GRAPHICS, emptyList())) { graphics() }
    sections += safe(DeviceSection(DeviceSectionKind.MEMORY, emptyList())) { memory() }
    sections += safe(DeviceSection(DeviceSectionKind.STORAGE, emptyList())) { storage() }
    sections += safe(DeviceSection(DeviceSectionKind.DISPLAY, emptyList())) { display() }
    sections += safe(DeviceSection(DeviceSectionKind.BATTERY, emptyList())) { battery() }
    return DeviceInfo(sections.filter { it.items.isNotEmpty() }, adapters)
}

// ---------------------------------------------------------------- helpers

/** Runs a PowerShell script that prints `key=value` lines; `---` separates records. */
private fun psRecords(script: String): List<Map<String, String>> {
    val out = runCommand("powershell", "-NoProfile", "-NonInteractive", "-Command", script, timeoutSec = 20)
    return out
        .split("---")
        .map { block ->
            block
                .lines()
                .mapNotNull { l ->
                    l.indexOf('=').takeIf { it > 0 }?.let {
                        l.substring(0, it).trim() to
                            l.substring(it + 1).trim()
                    }
                }.toMap()
        }.filter { it.isNotEmpty() }
}

private fun cim(
    cls: String,
    vararg props: String,
): List<Map<String, String>> =
    psRecords(
        "Get-CimInstance $cls | ForEach-Object { " + props.joinToString("; ") { "\"$it=\" + \$_.$it" } + "; '---' }",
    )

private fun readFile(path: String): String = safe("") { File(path).readText().trim() }

private fun sysctl(key: String): String = runCommand("sysctl", "-n", key).trim()

private fun osRelease(): String =
    safe("") {
        File("/etc/os-release")
            .readLines()
            .firstOrNull {
                it.startsWith("PRETTY_NAME=")
            }?.substringAfter('=')
            ?.trim('"')
            .orEmpty()
    }

// ---------------------------------------------------------------- sections

private fun system(): DeviceSection {
    val items = mutableListOf<DeviceItem>()
    val host =
        safe("") {
            java.net.InetAddress
                .getLocalHost()
                .hostName
        }
    if (host.isNotBlank()) items += DeviceItem(DeviceField.HOSTNAME, value = host)
    when {
        isWin -> {
            cim("Win32_ComputerSystem", "Manufacturer", "Model").firstOrNull()?.let {
                items += DeviceItem(DeviceField.MANUFACTURER, value = it["Manufacturer"].orEmpty())
                items += DeviceItem(DeviceField.MODEL, value = it["Model"].orEmpty())
            }
            cim("Win32_BaseBoard", "Manufacturer", "Product").firstOrNull()?.let {
                items +=
                    DeviceItem(
                        DeviceField.BOARD,
                        value = "${it["Manufacturer"].orEmpty()} ${it["Product"].orEmpty()}".trim(),
                    )
            }
            cim("Win32_BIOS", "SMBIOSBIOSVersion").firstOrNull()?.get("SMBIOSBIOSVersion")?.let {
                items +=
                    DeviceItem(DeviceField.BIOS, value = it)
            }
            val caption = cim("Win32_OperatingSystem", "Caption", "Version", "BuildNumber").firstOrNull()
            items += DeviceItem(DeviceField.OS, value = caption?.get("Caption") ?: System.getProperty("os.name"))
            items +=
                DeviceItem(
                    DeviceField.OS_VERSION,
                    value =
                        caption?.let { "${it["Version"]} (build ${it["BuildNumber"]})" }
                            ?: System.getProperty("os.version").orEmpty(),
                )
        }
        isMac -> {
            val model = sysctl("hw.model")
            if (model.isNotBlank()) items += DeviceItem(DeviceField.MODEL, value = model)
            items += DeviceItem(DeviceField.MANUFACTURER, value = "Apple")
            items += DeviceItem(DeviceField.OS, value = "macOS " + runCommand("sw_vers", "-productVersion").trim())
            items += DeviceItem(DeviceField.OS_VERSION, value = runCommand("sw_vers", "-buildVersion").trim())
        }
        else -> {
            val dmi = "/sys/class/dmi/id/"
            readFile(dmi + "sys_vendor").takeIf { it.isNotBlank() }?.let {
                items +=
                    DeviceItem(DeviceField.MANUFACTURER, value = it)
            }
            readFile(dmi + "product_name").takeIf { it.isNotBlank() }?.let {
                items +=
                    DeviceItem(DeviceField.MODEL, value = it)
            }
            val board = (readFile(dmi + "board_vendor") + " " + readFile(dmi + "board_name")).trim()
            if (board.isNotBlank()) items += DeviceItem(DeviceField.BOARD, value = board)
            readFile(dmi + "bios_version").takeIf { it.isNotBlank() }?.let {
                items +=
                    DeviceItem(DeviceField.BIOS, value = it)
            }
            items += DeviceItem(DeviceField.OS, value = osRelease().ifBlank { System.getProperty("os.name").orEmpty() })
        }
    }
    items += DeviceItem(DeviceField.ARCHITECTURE, value = System.getProperty("os.arch").orEmpty())
    if (!isWin) items += DeviceItem(DeviceField.KERNEL, value = System.getProperty("os.version").orEmpty())
    return DeviceSection(DeviceSectionKind.SYSTEM, items.filter { it.value.isNotBlank() })
}

private fun processor(): DeviceSection {
    val items = mutableListOf<DeviceItem>()
    val threads = Runtime.getRuntime().availableProcessors()
    when {
        isWin ->
            cim("Win32_Processor", "Name", "NumberOfCores", "MaxClockSpeed").firstOrNull()?.let {
                items += DeviceItem(DeviceField.CPU, value = it["Name"].orEmpty().replace(Regex("\\s+"), " "))
                it["NumberOfCores"]?.let { c -> items += DeviceItem(DeviceField.CORES, value = c) }
                it["MaxClockSpeed"]?.toLongOrNull()?.let { mhz ->
                    items +=
                        DeviceItem(DeviceField.MAX_FREQ, value = "${fmt1(mhz / 1000.0)} GHz")
                }
            }
        isMac -> {
            items += DeviceItem(DeviceField.CPU, value = sysctl("machdep.cpu.brand_string"))
            sysctl("hw.physicalcpu").takeIf { it.isNotBlank() }?.let {
                items +=
                    DeviceItem(DeviceField.CORES, value = it)
            }
        }
        else -> {
            val lines = safe(emptyList()) { File("/proc/cpuinfo").readLines() }
            lines.firstOrNull { it.startsWith("model name") }?.substringAfter(":")?.trim()?.let {
                items +=
                    DeviceItem(DeviceField.CPU, value = it)
            }
            val phys =
                lines
                    .filter { it.startsWith("core id") }
                    .map { it.substringAfter(":").trim() }
                    .distinct()
                    .size
            if (phys > 0) items += DeviceItem(DeviceField.CORES, value = phys.toString())
            val maxKhz = readFile("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq").toLongOrNull()
            if (maxKhz != null) items += DeviceItem(DeviceField.MAX_FREQ, value = "${fmt1(maxKhz / 1_000_000.0)} GHz")
        }
    }
    items += DeviceItem(DeviceField.THREADS, value = threads.toString())
    return DeviceSection(DeviceSectionKind.PROCESSOR, items.filter { it.value.isNotBlank() })
}

private fun graphics(): DeviceSection {
    val gpus: List<String> =
        when {
            isWin ->
                cim(
                    "Win32_VideoController",
                    "Name",
                    "DriverVersion",
                ).map { "${it["Name"]}|${it["DriverVersion"].orEmpty()}" }
            isMac ->
                runCommand("system_profiler", "SPDisplaysDataType", timeoutSec = 20)
                    .lines()
                    .filter { it.trim().startsWith("Chipset Model:") }
                    .map { it.substringAfter(":").trim() + "|" }
            else ->
                runCommand("sh", "-c", "lspci 2>/dev/null | grep -Ei 'vga|3d controller|display controller'")
                    .lines()
                    .filter { it.isNotBlank() }
                    .map { it.substringAfter(": ").trim() + "|" }
        }
    return DeviceSection(
        DeviceSectionKind.GRAPHICS,
        gpus.flatMap { g ->
            val (name, driver) = g.split("|").let { it[0] to it.getOrElse(1) { "" } }
            listOfNotNull(
                DeviceItem(DeviceField.GPU, value = name),
                driver
                    .takeIf {
                        it.isNotBlank()
                    }?.let { DeviceItem(DeviceField.DRIVER, value = it) },
            )
        },
    )
}

private fun memory(): DeviceSection {
    var total = 0L
    var free = 0L
    safe(Unit) {
        val bean =
            java.lang.management.ManagementFactory
                .getOperatingSystemMXBean() as com.sun.management.OperatingSystemMXBean
        total = bean.totalMemorySize
        free = bean.freeMemorySize
    }
    if (total <= 0 && !isWin && !isMac) {
        val kb = { key: String ->
            safe(0L) {
                File("/proc/meminfo")
                    .readLines()
                    .first { it.startsWith(key) }
                    .filter { c -> c.isDigit() }
                    .toLong() *
                    1024
            }
        }
        total = kb("MemTotal")
        free = kb("MemAvailable")
    }
    if (total <= 0 && isWin) {
        cim(
            "Win32_ComputerSystem",
            "TotalPhysicalMemory",
        ).firstOrNull()?.get("TotalPhysicalMemory")?.toLongOrNull()?.let {
            total =
                it
        }
    }
    return DeviceSection(
        DeviceSectionKind.MEMORY,
        if (total > 0) {
            listOfNotNull(
                DeviceItem(DeviceField.RAM_TOTAL, value = formatBytes(total)),
                if (free > 0) DeviceItem(DeviceField.RAM_FREE, value = formatBytes(free)) else null,
            )
        } else {
            emptyList()
        },
    )
}

private fun storage(): DeviceSection {
    val skip =
        setOf(
            "tmpfs",
            "devtmpfs",
            "squashfs",
            "overlay",
            "proc",
            "sysfs",
            "cgroup",
            "cgroup2",
            "efivarfs",
            "ramfs",
            "devfs",
            "autofs",
        )
    val items =
        safe(emptyList()) {
            java.nio.file.FileSystems
                .getDefault()
                .fileStores
                .asSequence()
                .filter { it.type() !in skip }
                .mapNotNull { fs ->
                    safe(null) {
                        val total = fs.totalSpace
                        if (total <=
                            0
                        ) {
                            null
                        } else {
                            DeviceItem(
                                name =
                                    fs.toString().substringBeforeLast(" (").ifBlank {
                                        fs.name()
                                    },
                                value = "${formatBytes(fs.usableSpace)} / ${formatBytes(total)} · ${fs.type()}",
                            )
                        }
                    }
                }.distinctBy { it.name }
                .toList()
        }
    return DeviceSection(DeviceSectionKind.STORAGE, items)
}

private fun display(): DeviceSection =
    DeviceSection(
        DeviceSectionKind.DISPLAY,
        safe(emptyList()) {
            java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().screenDevices.flatMapIndexed { i, d ->
                val m = d.displayMode
                val hz =
                    m.refreshRate
                        .takeIf { it > 0 }
                        ?.let { " · $it Hz" }
                        .orEmpty()
                listOf(DeviceItem(name = "#${i + 1}", value = "${m.width} × ${m.height}$hz"))
            }
        },
    )

private fun battery(): DeviceSection {
    val items = mutableListOf<DeviceItem>()
    when {
        isWin ->
            cim("Win32_Battery", "EstimatedChargeRemaining", "BatteryStatus").firstOrNull()?.let {
                it["EstimatedChargeRemaining"]?.let { v ->
                    items +=
                        DeviceItem(DeviceField.BATTERY_LEVEL, value = "$v %")
                }
                items +=
                    DeviceItem(
                        DeviceField.BATTERY_STATE,
                        value =
                            if (it["BatteryStatus"] ==
                                "1"
                            ) {
                                "Discharging"
                            } else {
                                "Charging"
                            },
                    )
            }
        !isMac -> {
            val bat =
                File("/sys/class/power_supply").listFiles()?.firstOrNull {
                    readFile(it.path + "/type") ==
                        "Battery"
                }
            if (bat != null) {
                readFile(bat.path + "/capacity").takeIf { it.isNotBlank() }?.let {
                    items +=
                        DeviceItem(DeviceField.BATTERY_LEVEL, value = "$it %")
                }
                readFile(bat.path + "/status").takeIf { it.isNotBlank() }?.let {
                    items +=
                        DeviceItem(DeviceField.BATTERY_STATE, value = it)
                }
                readFile(bat.path + "/technology").takeIf { it.isNotBlank() }?.let {
                    items +=
                        DeviceItem(DeviceField.BATTERY_TECH, value = it)
                }
            }
        }
        else -> {
            val out = runCommand("pmset", "-g", "batt")
            Regex("(\\d+)%; (\\w[\\w ]*);").find(out)?.let {
                items += DeviceItem(DeviceField.BATTERY_LEVEL, value = "${it.groupValues[1]} %")
                items +=
                    DeviceItem(
                        DeviceField.BATTERY_STATE,
                        value =
                            it.groupValues[2].replaceFirstChar { c ->
                                c.uppercase()
                            },
                    )
            }
        }
    }
    return DeviceSection(DeviceSectionKind.BATTERY, items)
}

// ---------------------------------------------------------------- network adapters

private fun macOf(ni: NetworkInterface): String =
    safe("") {
        ni.hardwareAddress?.joinToString(":") { "%02X".format(it) }.orEmpty()
    }

private fun collectAdapters(): List<NetworkAdapter> {
    val nis =
        NetworkInterface
            .getNetworkInterfaces()
            .asSequence()
            .filter {
                !it.isLoopback && macOf(it).isNotBlank()
            }.toList()
    val byMac: Map<String, Map<String, String>> =
        if (isWin) {
            psRecords(
                "Get-NetAdapter -Physical | ForEach-Object { \"Name=\" + \$_.Name; \"Desc=\" + \$_.InterfaceDescription; " +
                    "\"Status=\" + \$_.Status; \"Speed=\" + \$_.LinkSpeed; \"Mac=\" + \$_.MacAddress; \"Media=\" + \$_.PhysicalMediaType; " +
                    "\"Driver=\" + \$_.DriverInformation; '---' }",
            ).associateBy { it["Mac"].orEmpty().replace('-', ':').uppercase() }
        } else {
            emptyMap()
        }
    val macPorts: Map<String, String> =
        if (isMac) {
            // device (en0) -> "Wi-Fi" / "Thunderbolt Ethernet"…
            val out = runCommand("networksetup", "-listallhardwareports")
            out.split("Hardware Port:").drop(1).associate { b ->
                (
                    Regex("Device: (\\S+)")
                        .find(b)
                        ?.groupValues
                        ?.get(1)
                        .orEmpty()
                ) to b.lines().first().trim()
            }
        } else {
            emptyMap()
        }

    return nis
        .mapNotNull { ni ->
            val mac = macOf(ni)
            val win = byMac[mac]
            if (isWin && win == null) return@mapNotNull null // skip VPN / virtual / Hyper-V adapters
            if (!isWin &&
                (
                    ni.isVirtual ||
                        ni.name.startsWith("docker") ||
                        ni.name.startsWith("veth") ||
                        ni.name.startsWith("br-") ||
                        ni.name.startsWith("virbr") ||
                        ni.name.startsWith("utun") ||
                        ni.name.startsWith("awdl") ||
                        ni.name.startsWith("llw") ||
                        ni.name.startsWith("bridge")
                )
            ) {
                return@mapNotNull null
            }

            val sys = "/sys/class/net/${ni.name}"
            val wireless = File("$sys/wireless").exists() || File("$sys/phy80211").exists()
            val type =
                when {
                    isWin ->
                        if ("802.11" in
                            win?.get("Media").orEmpty()
                        ) {
                            AdapterType.WIFI
                        } else if ("802.3" in
                            win?.get("Media").orEmpty()
                        ) {
                            AdapterType.ETHERNET
                        } else {
                            AdapterType.OTHER
                        }
                    isMac ->
                        macPorts[ni.name].orEmpty().let { p ->
                            when {
                                "Wi-Fi" in p -> AdapterType.WIFI
                                "Ethernet" in p ||
                                    "LAN" in p -> AdapterType.ETHERNET
                                "Bluetooth" in p -> AdapterType.BLUETOOTH
                                else -> AdapterType.OTHER
                            }
                        }
                    wireless -> AdapterType.WIFI
                    ni.name.startsWith("en") || ni.name.startsWith("eth") -> AdapterType.ETHERNET
                    else -> AdapterType.OTHER
                }
            val connected =
                if (isWin) {
                    win?.get("Status") == "Up"
                } else {
                    safe(false) {
                        ni.isUp &&
                            ni.inetAddresses.hasMoreElements()
                    }
                }
            val speed =
                when {
                    isWin ->
                        win
                            ?.get(
                                "Speed",
                            ).orEmpty()
                            .replace("Gbps", " Gbps")
                            .replace("Mbps", " Mbps")
                            .replace("  ", " ")
                            .trim()
                    File(
                        "$sys/speed",
                    ).exists() -> readFile("$sys/speed").toLongOrNull()?.let { formatMbps(it) }.orEmpty()
                    else -> ""
                }
            val addrs =
                ni.inetAddresses
                    .asSequence()
                    .filter { it is Inet4Address || (it is Inet6Address && !it.isLinkLocalAddress) }
                    .mapNotNull { it.hostAddress?.substringBefore('%') }
                    .toList()
            val driver =
                if (isWin) {
                    win?.get("Driver").orEmpty()
                } else {
                    safe("") { File("$sys/device/driver").canonicalFile.name }
                        .takeIf {
                            it !=
                                "driver"
                        }.orEmpty()
                }
            val desc =
                when {
                    isWin -> win?.get("Desc").orEmpty()
                    isMac -> macPorts[ni.name].orEmpty()
                    else -> pciName(ni.name)
                }
            NetworkAdapter(
                name = if (isWin) win?.get("Name") ?: ni.displayName else ni.name,
                description = desc.ifBlank { ni.displayName.orEmpty() },
                type = type,
                connected = connected,
                speed = speed,
                mac = mac,
                addresses = addrs,
                driver = driver,
                extra = listOfNotNull(safe(0) { ni.mtu }.takeIf { it > 0 }?.let { "MTU $it" }),
            )
        }.sortedWith(compareBy({ it.type != AdapterType.ETHERNET }, { !it.connected }, { it.name }))
}

/** PCI / USB controller name of a Linux interface (e.g. "Intel I219-V Ethernet"), through lspci when present. */
private fun pciName(iface: String): String =
    safe("") {
        val dev = File("/sys/class/net/$iface/device")
        if (!dev.exists()) return@safe ""
        val slot =
            File(dev.path + "/uevent").readLines().firstOrNull { it.startsWith("PCI_SLOT_NAME=") }?.substringAfter('=')
                ?: return@safe ""
        runCommand("lspci", "-s", slot).substringAfter(": ", "").trim()
    }

/** Standards and bands of the Wi-Fi adapter (Windows: netsh; elsewhere: unavailable without a dedicated tool). */
private fun wifiCaps(): DeviceSection {
    if (!isWin) return DeviceSection(DeviceSectionKind.NETWORK, emptyList())
    val tok = Regex("802\\.11[a-z]{1,2}")
    val drivers = runCommand("netsh", "wlan", "show", "drivers")
    val std =
        drivers
            .lines()
            .filter { tok.containsMatchIn(it) }
            .flatMap { l -> tok.findAll(l).map { it.value } }
            .mapNotNull { wifiStandardName(it) }
            .distinct()
    val bands =
        Regex("(2\\.4|5|6) ?GHz")
            .findAll(drivers)
            .map { "${it.groupValues[1]} GHz" }
            .distinct()
            .toList()
    val cur =
        runCommand("netsh", "wlan", "show", "interfaces")
            .lines()
            .firstNotNullOfOrNull { l -> tok.find(l)?.value?.let { wifiStandardName(it) } }
    return DeviceSection(
        DeviceSectionKind.NETWORK,
        listOfNotNull(
            if (std.isNotEmpty()) DeviceItem(DeviceField.WIFI_STANDARDS, value = std.joinToString(", ")) else null,
            if (bands.isNotEmpty()) DeviceItem(DeviceField.WIFI_BANDS, value = bands.joinToString(", ")) else null,
            cur?.let { DeviceItem(DeviceField.WIFI_CURRENT, value = it) },
        ),
    )
}
