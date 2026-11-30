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
package app.signalio.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import app.signalio.data.prefs.AppLanguage
import app.signalio.data.device.AdapterType
import app.signalio.data.device.DeviceField
import app.signalio.data.device.DeviceSectionKind
import app.signalio.data.prefs.DistanceUnit
import app.signalio.data.prefs.FontOption
import app.signalio.data.prefs.SignalUnit
import app.signalio.data.prefs.SpeedUnit
import app.signalio.data.prefs.ThemeMode
import app.signalio.data.prefs.ThemePaletteStyle
import app.signalio.domain.analysis.Insight
import app.signalio.domain.analysis.InsightKind
import app.signalio.ui.navigation.Tab
import kotlin.math.round

interface Strings {
    val sessionRecord: String
    val sessionStop: String
    val sessionScans: String
    val sessionExport: String
    val sessionClear: String
    val alertsTitle: String
    val alertsDesc: String
    val alertThreshold: String
    val alertBelow: String
    val savePdf: String
    val reportTitle: String
    val exportPoints: String
    val statsTitle: String
    val statMin: String
    val statAvg: String
    val statMax: String
    val statStd: String
    val statSeen: String
    val viewTable: String
    val viewAvailable: String
    val countryTitle: String
    val countryDesc: String
    val countryNote: String
    val noChannelsAllowed: String
    fun countryName(c: app.signalio.core.util.Country): String
    val saveJson: String
    val shareJson: String
    val bestAlternative: String
    val filterSecurity: String
    val filterStrength: String
    val searchNetworks: String
    val sortBy: String
    val sortSignalDesc: String
    val sortSignalAsc: String
    val sortNameAsc: String
    val sortChannelAsc: String
    val sortBandAsc: String
    val saveFile: String
    val shareText: String
    val saveCsv: String
    val shareCsv: String
    val dateLabel: String
    val connectionAtTest: String
    val networkName: String
    val viewAllHistory: String
    val showLess: String
    val deleteEntry: String
    val exportHistory: String
    val netCountLabel: String
    val recommended: String
    val noSearchResult: String
    val copied: String
    val exportMenu: String
    // device
    val secDevice: String
    val catDeviceDesc: String
    val deviceLoading: String
    val deviceUnavailable: String
    val deviceShare: String
    val deviceRefresh: String
    val networkAdapters: String
    val noEthernet: String
    val adapterConnected: String
    val adapterDisconnected: String
    val macUnavailable: String
    val macInfoTitle: String
    val macInfoBody: String
    fun deviceValue(v: String): String
    fun deviceSection(k: DeviceSectionKind): String
    fun deviceField(f: DeviceField): String
    fun adapterType(a: AdapterType): String
    // general
    val tagline: String
    val close: String
    val cancel: String
    val save: String
    val clearAction: String
    val resetAction: String
    val change: String
    val undo: String
    val all: String
    val favorites: String
    val connectedPill: String
    val unknown: String
    val hiddenNetwork: String
    val channelShort: String
    fun tab(t: Tab): String

    // networks
    val networksNearby: String
    fun strongest(ssid: String, signal: String): String
    val noMatch: String
    val insightsTitle: String
    val warning: String
    fun insightTitle(i: Insight): String
    fun insightDetail(i: Insight): String
    val selectNetwork: String

    // connection
    val connectionTitle: String
    val notConnected: String
    val notConnectedHint: String
    val nameUnavailable: String
    val linkSpeed: String
    val ipAddress: String
    val gateway: String
    val dns: String
    fun txRx(tx: Int, rx: Int): String

    // detail
    val signalHistory: String
    val secSignal: String
    val strength: String
    val quality: String
    val estDistance: String
    val lastSeen: String
    val secNetwork: String
    val vendor: String
    val security: String
    val wifiStandard: String
    val apsSameName: String
    val secChannel: String
    val band: String
    val channel: String
    val frequency: String
    val centerFreq: String
    val freqRange: String
    val width: String
    val onThisChannel: String
    val overlapping: String
    val bssid: String
    val qExcellent: String
    val qGood: String
    val qFair: String
    val qWeak: String
    val qVeryWeak: String

    // channels
    val viewGraph: String
    val viewRating: String
    val viewTime: String
    val noNetworksBand: String
    val hintTapCurve: String
    fun selectedInfo(ssid: String, dbm: Int, ch: Int, width: Int): String
    fun bestChannel(ch: Int, aps: Int, score: Float): String
    fun channelN(ch: Int): String
    fun apCount(n: Int): String

    // heatmap
    val hmNoGps: String
    val hmGpsOff: String
    val hmWaiting: String
    fun hmReady(acc: Int): String
    val record: String
    val pause: String
    val markHere: String
    val hmPlan: String
    val hmChangePlan: String
    val hmRemovePlan: String
    val hmPlanWidth: String
    val hmPlanWidthDesc: String
    val hmViewSignal: String
    val hmViewCoverage: String
    val hmTapToMeasure: String
    val hmExportSvg: String
    val hmExportProject: String
    val hmOpenProject: String
    val hmShareSummary: String
    val hmExportCsvAll: String
    val hmZoomReset: String
    val hmAps: String
    val hmThreshold: String
    val hmOpacity: String
    val hmNoReadings: String
    val hmProjectInvalid: String
    val hmPlanInvalid: String
    val hmHint: String
    val hmMetricAvg: String
    val hmMetricMin: String
    val hmMetricMax: String
    val hmMetricCov: String
    val hmBestAp: String
    fun measurements(n: Int): String

    // speed
    val server: String
    val tapToSetUrl: String
    val ready: String
    val measuringLatency: String
    val download: String
    val upload: String
    val ping: String
    val jitter: String
    val testFailed: String
    val done: String
    val startTest: String
    val stopTest: String
    val tryAnotherServer: String
    val uploadUnsupported: String
    fun uploadFailed(reason: String): String
    val liveSpeed: String
    val resultTitle: String
    val usageTitle: String
    val usage4k: String
    val usageHd: String
    val usageBrowse: String
    val usageCalls: String
    val usageGaming: String
    val ratingExcellent: String
    val ratingGood: String
    val ratingFair: String
    val ratingPoor: String
    val historyTitle: String
    val historyEmpty: String
    val clearHistory: String
    val customServer: String
    val downloadUrlLabel: String
    val uploadUrlLabel: String
    fun country(s: String): String

    // detail+
    val secBands: String
    val secAccessPoints: String
    val secSecurityDetails: String
    val protocol: String
    val authentication: String
    val encryption: String
    val wps: String
    val yes: String
    val no: String
    val thisAp: String
    val bandsUsed: String
    // speed+
    val secSpeedDetails: String
    val serverHost: String
    val publicIp: String
    val serverLocation: String
    val pingMin: String
    val pingAvg: String
    val pingMax: String
    val avgSpeed: String
    val peakSpeed: String
    val dataUsed: String
    val totalTime: String
    fun dataSize(bytes: Long): String
    // heatmap+
    val mapOff: String
    val mapPlan: String
    val mapSatellite: String
    val mapWaitingFix: String

    // settings
    val language: String
    val languageDesc: String
    val secAppearance: String
    val secUnits: String
    val secScanning: String
    val secSpeed: String
    val secData: String
    val secAbout: String
    val back: String
    val catAppearanceDesc: String
    val catUnitsDesc: String
    val catScanningDesc: String
    val catSpeedDesc: String
    val catDataDesc: String
    val catAboutDesc: String
    val secColors: String
    val secLook: String
    val reduceMotion: String
    val reduceMotionDesc: String
    val compactCards: String
    val compactCardsDesc: String
    val showVendor: String
    val showVendorDesc: String
    val saveSpeedHistory: String
    val saveSpeedHistoryDesc: String
    val defaultMap: String
    val defaultMapDesc: String
    val licensesTitle: String
    val licensesDesc: String
    val licensesIntro: String
    val licenseNoteMetrolist: String
    val previewTitle: String
    val previewBody: String
    val openSourceLibs: String
    val dataAttribution: String
    val theme: String
    val themeDesc: String
    val dynamicColor: String
    val dynamicColorDesc: String
    val paletteStyle: String
    val paletteStyleDesc: String
    val accentColor: String
    val accentDesc: String
    val pureBlack: String
    val pureBlackDesc: String
    val font: String
    val fontDesc: String
    val signalUnit: String
    val distanceUnit: String
    val distanceDesc: String
    val speedUnit: String
    val scanInterval: String
    val scanIntervalDesc: String
    val showHidden: String
    val showHiddenDesc: String
    val historyLength: String
    val historyLengthDesc: String
    fun samples(n: Int): String
    val defaultBand: String
    val defaultBandDesc: String
    val testServer: String
    val testServerDesc: String
    val testDuration: String
    val testDurationDesc: String
    fun seconds(n: Int): String
    val favoriteNetworks: String
    fun savedCount(n: Int): String
    val license: String
    val licenseDesc: String
    val credits: String
    val creditsDesc: String
    val resetSettings: String
    val resetSettingsDesc: String
    val resetTitle: String
    val resetBody: String
    val clearFavTitle: String
    val clearFavBody: String
    val backupTitle: String
    val backupDesc: String
    val exportBackup: String
    val exportBackupDesc: String
    val importBackup: String
    val importBackupDesc: String
    val includeHistory: String
    val includeHistoryDesc: String
    val clearSpeedHistory: String
    val clearSpeedHistoryDesc: String
    val clearSpeedTitle: String
    val clearSpeedBody: String
    val importDoneTitle: String
    val importFailTitle: String
    val importFailBody: String
    fun importDoneBody(n: Int): String
    fun themeModeLabel(m: ThemeMode): String
    fun paletteLabel(p: ThemePaletteStyle): String
    fun fontLabel(f: FontOption): String
    fun signalUnitLabel(u: SignalUnit): String
    fun distanceUnitLabel(u: DistanceUnit): String
    fun speedUnitLabel(u: SpeedUnit): String
    fun languageLabel(l: AppLanguage): String
}

private fun Float.r1(): String = (round(this * 10f) / 10f).toString()

object EnStrings : Strings {
    override val sessionRecord = "Record session"
    override val sessionStop = "Stop recording"
    override val sessionScans = "scans"
    override val sessionExport = "Export session"
    override val sessionClear = "Clear session"
    override val alertsTitle = "Signal alert"
    override val alertsDesc = "Warn when the connection drops below a threshold"
    override val alertThreshold = "Alert threshold"
    override val alertBelow = "Connection below your alert threshold"
    override val savePdf = "Save PDF report"
    override val reportTitle = "Wi-Fi report"
    override val exportPoints = "Export measurements (CSV)"
    override val statsTitle = "Signal statistics"
    override val statMin = "Minimum"
    override val statAvg = "Average"
    override val statMax = "Maximum"
    override val statStd = "Std. deviation"
    override val statSeen = "Seen in scans"
    override val viewTable = "Table"
    override val viewAvailable = "Region"
    override val countryTitle = "Country / region"
    override val countryDesc = "Sets which Wi-Fi channels are legal where you are"
    override val countryNote = "Indicative data from WiFiAnalyzer. Rules change: check your local regulator."
    override val noChannelsAllowed = "No channel allowed"
    override fun countryName(c: app.signalio.core.util.Country) = c.en
    override val saveJson = "Save as JSON"
    override val shareJson = "Share as JSON"
    override val bestAlternative = "Alternative"
    override val filterSecurity = "Security"
    override val filterStrength = "Min. signal"
    override val searchNetworks = "Search networks"
    override val sortBy = "Sort by"
    override val sortSignalDesc = "Strongest signal first"
    override val sortSignalAsc = "Weakest signal first"
    override val sortNameAsc = "Name (A to Z)"
    override val sortChannelAsc = "Channel"
    override val sortBandAsc = "Band"
    override val saveFile = "Save to a file"
    override val shareText = "Share as text"
    override val saveCsv = "Save as CSV"
    override val shareCsv = "Share as CSV"
    override val dateLabel = "Date"
    override val connectionAtTest = "Connection during the test"
    override val networkName = "Network"
    override val viewAllHistory = "Show all"
    override val showLess = "Show less"
    override val deleteEntry = "Delete this test"
    override val exportHistory = "Export history"
    override val netCountLabel = "networks"
    override val recommended = "Recommended"
    override val noSearchResult = "No network matches your search"
    override val copied = "Copied"
    override val exportMenu = "Share and export"
    override val secDevice = "My device"
    override val catDeviceDesc = "Hardware, system and network cards of this device"
    override val deviceLoading = "Reading hardware…"
    override val deviceUnavailable = "Hardware information is not available on this device."
    override val deviceShare = "Copy or share"
    override val deviceRefresh = "Refresh"
    override val networkAdapters = "Network cards"
    override val noEthernet = "No Ethernet card detected"
    override val adapterConnected = "Connected"
    override val adapterDisconnected = "Not connected"
    override val macUnavailable = "MAC address hidden by Android"
    override val macInfoTitle = "Why is the MAC address hidden?"
    override val macInfoBody = "Since Android 10, the system hides the hardware MAC address from apps, and no permission can unlock it. Android also uses a different, private MAC address for each Wi-Fi network. You can see the one used for a network in Settings › Wi-Fi › your network › Advanced › Privacy / MAC address type."
    override fun deviceValue(v: String) = when (v) {
        "Charging" -> "Charging"; "Discharging" -> "Discharging"; "Full" -> "Full"; "Not charging" -> "Not charging"
        "Supported" -> "Supported"; "Not supported" -> "Not supported"; else -> v
    }
    override fun deviceSection(k: DeviceSectionKind) = when (k) {
        DeviceSectionKind.SYSTEM -> "System"
        DeviceSectionKind.PROCESSOR -> "Processor"
        DeviceSectionKind.GRAPHICS -> "Graphics"
        DeviceSectionKind.MEMORY -> "Memory"
        DeviceSectionKind.STORAGE -> "Storage"
        DeviceSectionKind.DISPLAY -> "Display"
        DeviceSectionKind.BATTERY -> "Battery"
        DeviceSectionKind.NETWORK -> "Wi-Fi capabilities"
    }
    override fun deviceField(f: DeviceField) = when (f) {
        DeviceField.DEVICE -> "Device"
        DeviceField.MANUFACTURER -> "Manufacturer"
        DeviceField.MODEL -> "Model"
        DeviceField.OS -> "Operating system"
        DeviceField.OS_VERSION -> "Version"
        DeviceField.ARCHITECTURE -> "Architecture"
        DeviceField.KERNEL -> "Kernel"
        DeviceField.HOSTNAME -> "Computer name"
        DeviceField.SECURITY_PATCH -> "Security patch"
        DeviceField.BOARD -> "Motherboard"
        DeviceField.BIOS -> "BIOS / firmware"
        DeviceField.CPU -> "Processor"
        DeviceField.CORES -> "Cores"
        DeviceField.THREADS -> "Threads"
        DeviceField.MAX_FREQ -> "Max frequency"
        DeviceField.SOC -> "Chipset"
        DeviceField.GPU -> "Graphics card"
        DeviceField.DRIVER -> "Driver"
        DeviceField.RAM_TOTAL -> "Total RAM"
        DeviceField.RAM_FREE -> "Available RAM"
        DeviceField.RESOLUTION -> "Resolution"
        DeviceField.REFRESH_RATE -> "Refresh rate"
        DeviceField.DENSITY -> "Density"
        DeviceField.BATTERY_LEVEL -> "Level"
        DeviceField.BATTERY_STATE -> "State"
        DeviceField.BATTERY_TEMP -> "Temperature"
        DeviceField.BATTERY_TECH -> "Technology"
        DeviceField.WIFI_STANDARDS -> "Supported standards"
        DeviceField.WIFI_BANDS -> "Supported bands"
        DeviceField.WIFI_CURRENT -> "Current connection"
        DeviceField.WIFI_LINK -> "Link speed"
        DeviceField.WIFI_FEATURES -> "Wi-Fi features"
        DeviceField.CELLULAR -> "Cellular (4G/5G)"
    }
    override fun adapterType(a: AdapterType) = when (a) {
        AdapterType.ETHERNET -> "Ethernet"
        AdapterType.WIFI -> "Wi-Fi"
        AdapterType.CELLULAR -> "Cellular"
        AdapterType.BLUETOOTH -> "Bluetooth"
        AdapterType.OTHER -> "Other"
    }
    override val tagline = "Modern Wi-Fi analyzer"
    override val close = "Close"
    override val cancel = "Cancel"
    override val save = "Save"
    override val clearAction = "Clear"
    override val resetAction = "Reset"
    override val change = "Change"
    override val undo = "Undo"
    override val all = "All"
    override val favorites = "Favorites"
    override val connectedPill = "Connected"
    override val unknown = "Unknown"
    override val hiddenNetwork = "(hidden network)"
    override val channelShort = "ch"
    override fun tab(t: Tab) = when (t) {
        Tab.Networks -> "Networks"
        Tab.Channels -> "Channels"
        Tab.Heatmap -> "Heatmap"
        Tab.Speed -> "Speed"
        Tab.Settings -> "Settings"
    }

    override val networksNearby = "networks nearby"
    override fun strongest(ssid: String, signal: String) = "Strongest: $ssid ($signal)"
    override val noMatch = "No network matches this filter."
    override val insightsTitle = "Insights"
    override val warning = "Warning"
    override fun insightTitle(i: Insight) = when (i.kind) {
        InsightKind.OPEN -> "Open network: ${i.a}"
        InsightKind.WEAK_SECURITY -> "Weak security: ${i.a}"
        InsightKind.WEAK_CONNECTION -> "Weak connection"
        InsightKind.CROWDED -> "Crowded channel"
        InsightKind.OVERLAP -> "Overlapping channel"
        InsightKind.HIDDEN -> "Hidden networks"
        InsightKind.MULTIBAND -> "Multi-band networks"
    }
    override fun insightDetail(i: Insight) = when (i.kind) {
        InsightKind.OPEN -> "No encryption: traffic can be read by others."
        InsightKind.WEAK_SECURITY -> "Uses ${i.b}. WPA2 or WPA3 is recommended."
        InsightKind.WEAK_CONNECTION -> "Your signal is ${i.n} dBm. Move closer to the router."
        InsightKind.CROWDED -> "${i.n} other networks use channel ${i.a}. Try the Channels tab."
        InsightKind.OVERLAP -> "Channel ${i.a} overlaps its neighbours. Channels 1, 6 and 11 do not."
        InsightKind.HIDDEN -> "${i.n} networks do not broadcast a name."
        InsightKind.MULTIBAND -> "${i.n} networks are available on several bands."
    }
    override val selectNetwork = "Select a network to see its details"

    override val connectionTitle = "Connection"
    override val notConnected = "Not connected to Wi-Fi"
    override val notConnectedHint = "Connect to a network to see its details here."
    override val nameUnavailable = "Name unavailable (location permission needed)"
    override val linkSpeed = "Link speed"
    override val ipAddress = "IP address"
    override val gateway = "Gateway"
    override val dns = "DNS"
    override fun txRx(tx: Int, rx: Int) = "$tx up / $rx down Mbps"

    override val signalHistory = "Signal history"
    override val secSignal = "Signal"
    override val strength = "Strength"
    override val quality = "Quality"
    override val estDistance = "Estimated distance"
    override val lastSeen = "Last seen"
    override val secNetwork = "Network"
    override val vendor = "Vendor"
    override val security = "Security"
    override val wifiStandard = "Wi-Fi standard"
    override val apsSameName = "Access points with this name"
    override val secChannel = "Channel"
    override val band = "Band"
    override val channel = "Channel"
    override val frequency = "Frequency"
    override val centerFreq = "Center frequency"
    override val freqRange = "Frequency range"
    override val width = "Width"
    override val onThisChannel = "Networks on this channel"
    override val overlapping = "Overlapping networks"
    override val bssid = "BSSID"
    override val qExcellent = "Excellent"
    override val qGood = "Good"
    override val qFair = "Fair"
    override val qWeak = "Weak"
    override val qVeryWeak = "Very weak"

    override val viewGraph = "Graph"
    override val viewRating = "Rating"
    override val viewTime = "Time"
    override val noNetworksBand = "No networks on this band"
    override val hintTapCurve = "Tap a curve or a name to highlight a network"
    override fun selectedInfo(ssid: String, dbm: Int, ch: Int, width: Int) = "$ssid - $dbm dBm - channel $ch - $width MHz"
    override fun bestChannel(ch: Int, aps: Int, score: Float) = "Best channel: $ch ($aps AP, score ${score.r1()})"
    override fun channelN(ch: Int) = "Ch $ch"
    override fun apCount(n: Int) = "$n AP"

    override val hmNoGps = "Tap the plan to place measurements (no GPS on this device)."
    override val hmGpsOff = "Location is off or not allowed. Tap the plan to place measurements manually."
    override val hmWaiting = "Waiting for a GPS fix. Works best outdoors or in large open spaces."
    override fun hmReady(acc: Int) = "GPS accuracy +/- $acc m. Press Record and walk, or tap to add points."
    override val record = "Record"
    override val pause = "Pause"
    override val markHere = "Mark here"
    override val hmPlan = "Floor plan"
    override val hmChangePlan = "Change plan"
    override val hmRemovePlan = "Remove plan"
    override val hmPlanWidth = "Plan width"
    override val hmPlanWidthDesc = "Real width of the plan in metres, so distances and the scale are exact."
    override val hmViewSignal = "Signal"
    override val hmViewCoverage = "Coverage"
    override val hmTapToMeasure = "Tap the plan where you stand to measure. Long-press a point to delete it."
    override val hmExportSvg = "Export heatmap (SVG)"
    override val hmExportProject = "Save project (JSON)"
    override val hmOpenProject = "Open project"
    override val hmShareSummary = "Share summary"
    override val hmExportCsvAll = "Export measurements (CSV, all APs)"
    override val hmZoomReset = "Reset view"
    override val hmAps = "Access points"
    override val hmThreshold = "Coverage threshold"
    override val hmOpacity = "Opacity"
    override val hmNoReadings = "No access point heard yet."
    override val hmProjectInvalid = "This file is not a valid Signalio heatmap project."
    override val hmPlanInvalid = "This image could not be read."
    override val hmHint = "Pinch or scroll to zoom, drag to move."
    override val hmMetricAvg = "Average"
    override val hmMetricMin = "Weakest"
    override val hmMetricMax = "Strongest"
    override val hmMetricCov = "Covered"
    override val hmBestAp = "Best AP"
    override fun measurements(n: Int) = "$n measurements"

    override val server = "Server"
    override val tapToSetUrl = "Tap to set a URL"
    override val ready = "Ready"
    override val measuringLatency = "Measuring latency..."
    override val download = "Download"
    override val upload = "Upload"
    override val ping = "Ping"
    override val jitter = "Jitter"
    override val testFailed = "Test failed"
    override val done = "Done"
    override val startTest = "Start test"
    override val stopTest = "Stop"
    override val tryAnotherServer = "Try another server in the settings."
    override val uploadUnsupported = "This server does not support upload tests."
    override fun uploadFailed(reason: String) = "Upload failed: $reason"
    override val liveSpeed = "Live speed"
    override val resultTitle = "Result"
    override val usageTitle = "What your connection can handle"
    override val usage4k = "4K streaming"
    override val usageHd = "HD video"
    override val usageBrowse = "Web browsing"
    override val usageCalls = "Video calls"
    override val usageGaming = "Online gaming"
    override val ratingExcellent = "Excellent"
    override val ratingGood = "Good"
    override val ratingFair = "Fair"
    override val ratingPoor = "Poor"
    override val historyTitle = "History"
    override val historyEmpty = "Your results will appear here."
    override val clearHistory = "Clear history"
    override val customServer = "Custom server"
    override val downloadUrlLabel = "Download URL (a large file)"
    override val uploadUrlLabel = "Upload URL (optional)"
    override fun country(s: String) = s

    override val secBands = "Bands used"
    override val secAccessPoints = "Access points"
    override val secSecurityDetails = "Security details"
    override val protocol = "Protocol"
    override val authentication = "Authentication"
    override val encryption = "Encryption"
    override val wps = "WPS"
    override val yes = "Yes"
    override val no = "No"
    override val thisAp = "This access point"
    override val bandsUsed = "Bands used"
    override val secSpeedDetails = "Details"
    override val serverHost = "Server host"
    override val publicIp = "Your public IP"
    override val serverLocation = "Server location"
    override val pingMin = "Ping - minimum"
    override val pingAvg = "Ping - average"
    override val pingMax = "Ping - maximum"
    override val avgSpeed = "average"
    override val peakSpeed = "peak"
    override val dataUsed = "data used"
    override val totalTime = "Total time"
    override fun dataSize(bytes: Long) = if (bytes >= 1_000_000_000L) "${(bytes / 1e8).toFloat().div(10f).r1()} GB" else "${(bytes / 1e6).toFloat().r1()} MB"
    override val mapOff = "No map"
    override val mapPlan = "Plan"
    override val mapSatellite = "Satellite"
    override val mapWaitingFix = "The map appears once a GPS position is available."
    override val language = "Language"
    override val languageDesc = "Language of the app"
    override val secAppearance = "Appearance"
    override val secUnits = "Units"
    override val secScanning = "Scanning"
    override val secSpeed = "Speed test"
    override val secData = "Data"
    override val secAbout = "About"
    override val back = "Back"
    override val catAppearanceDesc = "Theme, colors, font, language, motion"
    override val catUnitsDesc = "Signal, distance and speed units"
    override val catScanningDesc = "Scan interval, history, default band"
    override val catSpeedDesc = "Server, duration, history"
    override val catDataDesc = "Favorites and saved data"
    override val catAboutDesc = "Version, licenses, credits, reset"
    override val secColors = "Colors"
    override val secLook = "Look and feel"
    override val reduceMotion = "Reduce motion"
    override val reduceMotionDesc = "Calmer, shorter animations"
    override val compactCards = "Compact network cards"
    override val compactCardsDesc = "Hide the signal bar and tags on network cards"
    override val showVendor = "Show manufacturer"
    override val showVendorDesc = "Show the device vendor tag on network cards"
    override val saveSpeedHistory = "Save speed test history"
    override val saveSpeedHistoryDesc = "Keep the last results in the speed test tab"
    override val defaultMap = "Heatmap background"
    override val defaultMapDesc = "Map shown behind the heatmap"
    override val licensesTitle = "Open-source licenses"
    override val licensesDesc = "Projects, libraries, fonts and data used by Signalio"
    override val licensesIntro = "Signalio is free software. It is built on the open-source work below; each project keeps its own license."
    override val licenseNoteMetrolist = "Files derived from Metrolist are GPL-3.0, so Signalio as a whole is distributed under GPL-3.0."
    override val previewTitle = "Preview"
    override val previewBody = "Your colors, shapes and font"
    override val openSourceLibs = "Libraries"
    override val dataAttribution = "Map data and imagery"
    override val theme = "Theme"
    override val themeDesc = "Light, dark or follow the system"
    override val dynamicColor = "Dynamic color"
    override val dynamicColorDesc = "Material You colors from your wallpaper (Android 12+)"
    override val paletteStyle = "Palette style"
    override val paletteStyleDesc = "How colors are generated from the accent"
    override val accentColor = "Accent color"
    override val accentDesc = "Used when dynamic color is off or unavailable"
    override val pureBlack = "Pure black"
    override val pureBlackDesc = "True black background in dark mode"
    override val font = "Font"
    override val fontDesc = "Typeface used across the app"
    override val signalUnit = "Signal strength"
    override val distanceUnit = "Distance"
    override val distanceDesc = "Estimated distance to access points"
    override val speedUnit = "Speed"
    override val scanInterval = "Scan interval"
    override val scanIntervalDesc = "Android limits foreground scans (about 4 per 2 minutes)"
    override val showHidden = "Show hidden networks"
    override val showHiddenDesc = "Networks that do not broadcast a name"
    override val historyLength = "History length"
    override val historyLengthDesc = "Samples kept for the time graph"
    override fun samples(n: Int) = "$n samples"
    override val defaultBand = "Default band"
    override val defaultBandDesc = "Used by channel graph and rating"
    override val testServer = "Test server"
    override val testServerDesc = "Where speed is measured"
    override val testDuration = "Test duration"
    override val testDurationDesc = "Per phase (download, upload)"
    override fun seconds(n: Int) = "$n seconds"
    override val favoriteNetworks = "Favorite networks"
    override fun savedCount(n: Int) = "$n saved"
    override val license = "License"
    override val licenseDesc = "GPL-3.0-or-later. Based on WiFiAnalyzer and Metrolist."
    override val credits = "Credits"
    override val creditsDesc = "Heatmap ideas from wifi-heatmapper and WaveScope (MIT). Fonts: Inter, Maple Mono (OFL)."
    override val resetSettings = "Reset settings"
    override val resetSettingsDesc = "Restore all defaults"
    override val resetTitle = "Reset settings?"
    override val resetBody = "All settings return to their default values."
    override val clearFavTitle = "Clear favorites?"
    override val clearFavBody = "All favorite networks will be removed."
    override val backupTitle = "Backup"
    override val backupDesc = ""
    override val exportBackup = "Export settings"
    override val exportBackupDesc = "Save your settings and favorites to a file"
    override val importBackup = "Import settings"
    override val importBackupDesc = "Restore from a Signalio backup file"
    override val includeHistory = "Include speed history"
    override val includeHistoryDesc = "Add past speed tests to the backup"
    override val clearSpeedHistory = "Speed test history"
    override val clearSpeedHistoryDesc = "Delete all saved speed test results"
    override val clearSpeedTitle = "Clear speed history?"
    override val clearSpeedBody = "All saved speed test results will be deleted."
    override val importDoneTitle = "Settings restored"
    override val importFailTitle = "Import failed"
    override val importFailBody = "This file is not a valid Signalio backup."
    override fun importDoneBody(n: Int) = "$n values restored."
    override fun themeModeLabel(m: ThemeMode) = when (m) {
        ThemeMode.SYSTEM -> "System default"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }
    override fun paletteLabel(p: ThemePaletteStyle) = when (p) {
        ThemePaletteStyle.TONAL_SPOT -> "Tonal spot"
        ThemePaletteStyle.VIBRANT -> "Vibrant"
        ThemePaletteStyle.EXPRESSIVE -> "Expressive"
        ThemePaletteStyle.RAINBOW -> "Rainbow"
        ThemePaletteStyle.FRUIT_SALAD -> "Fruit salad"
        ThemePaletteStyle.MONOCHROME -> "Monochrome"
        ThemePaletteStyle.NEUTRAL -> "Neutral"
        ThemePaletteStyle.CONTENT -> "Content"
    }
    override fun fontLabel(f: FontOption) = if (f == FontOption.SYSTEM) "System default" else f.label
    override fun signalUnitLabel(u: SignalUnit) = if (u == SignalUnit.DBM) "dBm" else "Percent"
    override fun distanceUnitLabel(u: DistanceUnit) = if (u == DistanceUnit.METERS) "Meters" else "Feet"
    override fun speedUnitLabel(u: SpeedUnit) = if (u == SpeedUnit.MBPS) "Megabits per second (Mbps)" else "Megabytes per second (MB/s)"
    override fun languageLabel(l: AppLanguage) = when (l) {
        AppLanguage.SYSTEM -> "System default"
        AppLanguage.ENGLISH -> "English"
        AppLanguage.FRENCH -> "Français"
    }
}

object FrStrings : Strings {
    override val sessionRecord = "Enregistrer une session"
    override val sessionStop = "Arrêter l'enregistrement"
    override val sessionScans = "scans"
    override val sessionExport = "Exporter la session"
    override val sessionClear = "Effacer la session"
    override val alertsTitle = "Alerte de signal"
    override val alertsDesc = "Prévenir quand la connexion passe sous un seuil"
    override val alertThreshold = "Seuil d'alerte"
    override val alertBelow = "Connexion sous votre seuil d'alerte"
    override val savePdf = "Enregistrer le rapport PDF"
    override val reportTitle = "Rapport Wi-Fi"
    override val exportPoints = "Exporter les mesures (CSV)"
    override val statsTitle = "Statistiques du signal"
    override val statMin = "Minimum"
    override val statAvg = "Moyenne"
    override val statMax = "Maximum"
    override val statStd = "Écart type"
    override val statSeen = "Présence dans les scans"
    override val viewTable = "Tableau"
    override val viewAvailable = "Pays"
    override val countryTitle = "Pays / région"
    override val countryDesc = "Détermine les canaux Wi-Fi autorisés là où vous êtes"
    override val countryNote = "Données indicatives issues de WiFiAnalyzer. La réglementation évolue : vérifiez auprès de votre autorité locale."
    override val noChannelsAllowed = "Aucun canal autorisé"
    override fun countryName(c: app.signalio.core.util.Country) = c.fr
    override val saveJson = "Enregistrer en JSON"
    override val shareJson = "Partager en JSON"
    override val bestAlternative = "Alternative"
    override val filterSecurity = "Sécurité"
    override val filterStrength = "Signal min."
    override val searchNetworks = "Rechercher un réseau"
    override val sortBy = "Trier par"
    override val sortSignalDesc = "Signal le plus fort d'abord"
    override val sortSignalAsc = "Signal le plus faible d'abord"
    override val sortNameAsc = "Nom (A à Z)"
    override val sortChannelAsc = "Canal"
    override val sortBandAsc = "Bande"
    override val saveFile = "Enregistrer dans un fichier"
    override val shareText = "Partager en texte"
    override val saveCsv = "Enregistrer en CSV"
    override val shareCsv = "Partager en CSV"
    override val dateLabel = "Date"
    override val connectionAtTest = "Connexion pendant le test"
    override val networkName = "Réseau"
    override val viewAllHistory = "Tout afficher"
    override val showLess = "Réduire"
    override val deleteEntry = "Supprimer ce test"
    override val exportHistory = "Exporter l'historique"
    override val netCountLabel = "réseaux"
    override val recommended = "Recommandé"
    override val noSearchResult = "Aucun réseau ne correspond à votre recherche"
    override val copied = "Copié"
    override val exportMenu = "Partager et exporter"
    override val secDevice = "Mon appareil"
    override val catDeviceDesc = "Composants, système et cartes réseau de cet appareil"
    override val deviceLoading = "Lecture du matériel…"
    override val deviceUnavailable = "Les informations matérielles ne sont pas disponibles sur cet appareil."
    override val deviceShare = "Copier ou partager"
    override val deviceRefresh = "Actualiser"
    override val networkAdapters = "Cartes réseau"
    override val noEthernet = "Aucune carte Ethernet détectée"
    override val adapterConnected = "Connectée"
    override val adapterDisconnected = "Non connectée"
    override val macUnavailable = "Adresse MAC masquée par Android"
    override val macInfoTitle = "Pourquoi l'adresse MAC est-elle masquée ?"
    override val macInfoBody = "Depuis Android 10, le système cache l'adresse MAC matérielle aux applications, et aucune autorisation ne permet de la débloquer. Android utilise aussi une adresse MAC privée différente pour chaque réseau Wi-Fi. Vous pouvez voir celle d'un réseau dans Réglages › Wi-Fi › votre réseau › Avancé › Confidentialité / type d'adresse MAC."
    override fun deviceValue(v: String) = when (v) {
        "Charging" -> "En charge"; "Discharging" -> "Sur batterie"; "Full" -> "Pleine"; "Not charging" -> "Ne charge pas"
        "Supported" -> "Pris en charge"; "Not supported" -> "Non pris en charge"; else -> v
    }
    override fun deviceSection(k: DeviceSectionKind) = when (k) {
        DeviceSectionKind.SYSTEM -> "Système"
        DeviceSectionKind.PROCESSOR -> "Processeur"
        DeviceSectionKind.GRAPHICS -> "Graphismes"
        DeviceSectionKind.MEMORY -> "Mémoire"
        DeviceSectionKind.STORAGE -> "Stockage"
        DeviceSectionKind.DISPLAY -> "Écran"
        DeviceSectionKind.BATTERY -> "Batterie"
        DeviceSectionKind.NETWORK -> "Capacités Wi-Fi"
    }
    override fun deviceField(f: DeviceField) = when (f) {
        DeviceField.DEVICE -> "Appareil"
        DeviceField.MANUFACTURER -> "Fabricant"
        DeviceField.MODEL -> "Modèle"
        DeviceField.OS -> "Système d'exploitation"
        DeviceField.OS_VERSION -> "Version"
        DeviceField.ARCHITECTURE -> "Architecture"
        DeviceField.KERNEL -> "Noyau"
        DeviceField.HOSTNAME -> "Nom de l'ordinateur"
        DeviceField.SECURITY_PATCH -> "Correctif de sécurité"
        DeviceField.BOARD -> "Carte mère"
        DeviceField.BIOS -> "BIOS / firmware"
        DeviceField.CPU -> "Processeur"
        DeviceField.CORES -> "Cœurs"
        DeviceField.THREADS -> "Threads"
        DeviceField.MAX_FREQ -> "Fréquence max."
        DeviceField.SOC -> "Puce"
        DeviceField.GPU -> "Carte graphique"
        DeviceField.DRIVER -> "Pilote"
        DeviceField.RAM_TOTAL -> "RAM totale"
        DeviceField.RAM_FREE -> "RAM disponible"
        DeviceField.RESOLUTION -> "Résolution"
        DeviceField.REFRESH_RATE -> "Fréquence d'affichage"
        DeviceField.DENSITY -> "Densité"
        DeviceField.BATTERY_LEVEL -> "Niveau"
        DeviceField.BATTERY_STATE -> "État"
        DeviceField.BATTERY_TEMP -> "Température"
        DeviceField.BATTERY_TECH -> "Technologie"
        DeviceField.WIFI_STANDARDS -> "Normes prises en charge"
        DeviceField.WIFI_BANDS -> "Bandes prises en charge"
        DeviceField.WIFI_CURRENT -> "Connexion actuelle"
        DeviceField.WIFI_LINK -> "Débit de liaison"
        DeviceField.WIFI_FEATURES -> "Fonctions Wi-Fi"
        DeviceField.CELLULAR -> "Cellulaire (4G/5G)"
    }
    override fun adapterType(a: AdapterType) = when (a) {
        AdapterType.ETHERNET -> "Ethernet"
        AdapterType.WIFI -> "Wi-Fi"
        AdapterType.CELLULAR -> "Cellulaire"
        AdapterType.BLUETOOTH -> "Bluetooth"
        AdapterType.OTHER -> "Autre"
    }
    override val tagline = "Analyseur Wi-Fi moderne"
    override val close = "Fermer"
    override val cancel = "Annuler"
    override val save = "Enregistrer"
    override val clearAction = "Effacer"
    override val resetAction = "Réinitialiser"
    override val change = "Modifier"
    override val undo = "Annuler"
    override val all = "Tous"
    override val favorites = "Favoris"
    override val connectedPill = "Connecté"
    override val unknown = "Inconnu"
    override val hiddenNetwork = "(réseau masqué)"
    override val channelShort = "can."
    override fun tab(t: Tab) = when (t) {
        Tab.Networks -> "Réseaux"
        Tab.Channels -> "Canaux"
        Tab.Heatmap -> "Carte"
        Tab.Speed -> "Débit"
        Tab.Settings -> "Réglages"
    }

    override val networksNearby = "réseaux à proximité"
    override fun strongest(ssid: String, signal: String) = "Le plus fort : $ssid ($signal)"
    override val noMatch = "Aucun réseau ne correspond à ce filtre."
    override val insightsTitle = "Diagnostic"
    override val warning = "Attention"
    override fun insightTitle(i: Insight) = when (i.kind) {
        InsightKind.OPEN -> "Réseau ouvert : ${i.a}"
        InsightKind.WEAK_SECURITY -> "Sécurité faible : ${i.a}"
        InsightKind.WEAK_CONNECTION -> "Connexion faible"
        InsightKind.CROWDED -> "Canal encombré"
        InsightKind.OVERLAP -> "Canal qui se chevauche"
        InsightKind.HIDDEN -> "Réseaux masqués"
        InsightKind.MULTIBAND -> "Réseaux multi-bandes"
    }
    override fun insightDetail(i: Insight) = when (i.kind) {
        InsightKind.OPEN -> "Aucun chiffrement : le trafic peut être lu par d'autres."
        InsightKind.WEAK_SECURITY -> "Utilise ${i.b}. WPA2 ou WPA3 est recommandé."
        InsightKind.WEAK_CONNECTION -> "Votre signal est de ${i.n} dBm. Rapprochez-vous du routeur."
        InsightKind.CROWDED -> "${i.n} autres réseaux utilisent le canal ${i.a}. Essayez l'onglet Canaux."
        InsightKind.OVERLAP -> "Le canal ${i.a} chevauche ses voisins. Les canaux 1, 6 et 11 ne le font pas."
        InsightKind.HIDDEN -> "${i.n} réseaux ne diffusent pas leur nom."
        InsightKind.MULTIBAND -> "${i.n} réseaux sont disponibles sur plusieurs bandes."
    }
    override val selectNetwork = "Sélectionnez un réseau pour voir ses détails"

    override val connectionTitle = "Connexion"
    override val notConnected = "Non connecté au Wi-Fi"
    override val notConnectedHint = "Connectez-vous à un réseau pour voir ses détails ici."
    override val nameUnavailable = "Nom indisponible (autorisation de localisation requise)"
    override val linkSpeed = "Débit de liaison"
    override val ipAddress = "Adresse IP"
    override val gateway = "Passerelle"
    override val dns = "DNS"
    override fun txRx(tx: Int, rx: Int) = "$tx émission / $rx réception Mb/s"

    override val signalHistory = "Historique du signal"
    override val secSignal = "Signal"
    override val strength = "Puissance"
    override val quality = "Qualité"
    override val estDistance = "Distance estimée"
    override val lastSeen = "Dernier signal"
    override val secNetwork = "Réseau"
    override val vendor = "Fabricant"
    override val security = "Sécurité"
    override val wifiStandard = "Norme Wi-Fi"
    override val apsSameName = "Points d'accès portant ce nom"
    override val secChannel = "Canal"
    override val band = "Bande"
    override val channel = "Canal"
    override val frequency = "Fréquence"
    override val centerFreq = "Fréquence centrale"
    override val freqRange = "Plage de fréquences"
    override val width = "Largeur"
    override val onThisChannel = "Réseaux sur ce canal"
    override val overlapping = "Réseaux qui se chevauchent"
    override val bssid = "BSSID"
    override val qExcellent = "Excellente"
    override val qGood = "Bonne"
    override val qFair = "Moyenne"
    override val qWeak = "Faible"
    override val qVeryWeak = "Très faible"

    override val viewGraph = "Graphique"
    override val viewRating = "Évaluation"
    override val viewTime = "Temps"
    override val noNetworksBand = "Aucun réseau sur cette bande"
    override val hintTapCurve = "Touchez une courbe ou un nom pour mettre un réseau en évidence"
    override fun selectedInfo(ssid: String, dbm: Int, ch: Int, width: Int) = "$ssid - $dbm dBm - canal $ch - $width MHz"
    override fun bestChannel(ch: Int, aps: Int, score: Float) = "Meilleur canal : $ch ($aps PA, note ${score.r1()})"
    override fun channelN(ch: Int) = "Can. $ch"
    override fun apCount(n: Int) = "$n PA"

    override val hmNoGps = "Touchez le plan pour placer des mesures (pas de GPS sur cet appareil)."
    override val hmGpsOff = "La localisation est désactivée ou refusée. Touchez le plan pour placer les mesures à la main."
    override val hmWaiting = "En attente du GPS. Fonctionne mieux en extérieur ou dans de grands espaces dégagés."
    override fun hmReady(acc: Int) = "Précision GPS : +/- $acc m. Appuyez sur Enregistrer et marchez, ou touchez pour ajouter des points."
    override val record = "Enregistrer"
    override val pause = "Pause"
    override val markHere = "Marquer ici"
    override val hmPlan = "Plan d'étage"
    override val hmChangePlan = "Changer de plan"
    override val hmRemovePlan = "Retirer le plan"
    override val hmPlanWidth = "Largeur du plan"
    override val hmPlanWidthDesc = "Largeur réelle du plan en mètres, pour des distances et une échelle exactes."
    override val hmViewSignal = "Signal"
    override val hmViewCoverage = "Couverture"
    override val hmTapToMeasure = "Touchez le plan à l'endroit où vous êtes pour mesurer. Appui long sur un point pour le supprimer."
    override val hmExportSvg = "Exporter la carte (SVG)"
    override val hmExportProject = "Enregistrer le projet (JSON)"
    override val hmOpenProject = "Ouvrir un projet"
    override val hmShareSummary = "Partager le résumé"
    override val hmExportCsvAll = "Exporter les mesures (CSV, tous les AP)"
    override val hmZoomReset = "Recentrer la vue"
    override val hmAps = "Points d'accès"
    override val hmThreshold = "Seuil de couverture"
    override val hmOpacity = "Opacité"
    override val hmNoReadings = "Aucun point d'accès détecté pour l'instant."
    override val hmProjectInvalid = "Ce fichier n'est pas un projet de heatmap Signalio valide."
    override val hmPlanInvalid = "Cette image n'a pas pu être lue."
    override val hmHint = "Pincez ou faites défiler pour zoomer, glissez pour déplacer."
    override val hmMetricAvg = "Moyenne"
    override val hmMetricMin = "Plus faible"
    override val hmMetricMax = "Plus fort"
    override val hmMetricCov = "Couvert"
    override val hmBestAp = "Meilleur AP"
    override fun measurements(n: Int) = if (n <= 1) "$n mesure" else "$n mesures"

    override val server = "Serveur"
    override val tapToSetUrl = "Touchez pour saisir une adresse"
    override val ready = "Prêt"
    override val measuringLatency = "Mesure de la latence..."
    override val download = "Réception"
    override val upload = "Envoi"
    override val ping = "Ping"
    override val jitter = "Gigue"
    override val testFailed = "Échec du test"
    override val done = "Terminé"
    override val startTest = "Lancer le test"
    override val stopTest = "Arrêter"
    override val tryAnotherServer = "Essayez un autre serveur dans les réglages."
    override val uploadUnsupported = "Ce serveur ne permet pas de tester l'envoi."
    override fun uploadFailed(reason: String) = "Échec de l'envoi : $reason"
    override val liveSpeed = "Débit en direct"
    override val resultTitle = "Résultat"
    override val usageTitle = "Ce que votre connexion permet"
    override val usage4k = "Streaming 4K"
    override val usageHd = "Vidéo HD"
    override val usageBrowse = "Navigation web"
    override val usageCalls = "Appels vidéo"
    override val usageGaming = "Jeu en ligne"
    override val ratingExcellent = "Excellent"
    override val ratingGood = "Bon"
    override val ratingFair = "Moyen"
    override val ratingPoor = "Faible"
    override val historyTitle = "Historique"
    override val historyEmpty = "Vos résultats apparaîtront ici."
    override val clearHistory = "Effacer l'historique"
    override val customServer = "Serveur personnalisé"
    override val downloadUrlLabel = "Adresse de téléchargement (un gros fichier)"
    override val uploadUrlLabel = "Adresse d'envoi (facultatif)"
    override fun country(s: String) = when (s) {
        "Global network" -> "Réseau mondial"
        "Germany" -> "Allemagne"
        "Sweden" -> "Suède"
        "Your own URL" -> "Votre propre adresse"
        else -> s
    }

    override val secBands = "Bandes utilisées"
    override val secAccessPoints = "Points d'accès"
    override val secSecurityDetails = "Détails de sécurité"
    override val protocol = "Protocole"
    override val authentication = "Authentification"
    override val encryption = "Chiffrement"
    override val wps = "WPS"
    override val yes = "Oui"
    override val no = "Non"
    override val thisAp = "Ce point d'accès"
    override val bandsUsed = "Bandes utilisées"
    override val secSpeedDetails = "Détails"
    override val serverHost = "Hôte du serveur"
    override val publicIp = "Votre IP publique"
    override val serverLocation = "Emplacement du serveur"
    override val pingMin = "Ping - minimum"
    override val pingAvg = "Ping - moyen"
    override val pingMax = "Ping - maximum"
    override val avgSpeed = "moyenne"
    override val peakSpeed = "pic"
    override val dataUsed = "données utilisées"
    override val totalTime = "Durée totale"
    override fun dataSize(bytes: Long) = if (bytes >= 1_000_000_000L) "${(bytes / 1e8).toFloat().div(10f).r1().replace('.', ',')} Go" else "${(bytes / 1e6).toFloat().r1().replace('.', ',')} Mo"
    override val mapOff = "Sans carte"
    override val mapPlan = "Plan"
    override val mapSatellite = "Satellite"
    override val mapWaitingFix = "La carte s'affiche dès qu'une position GPS est disponible."
    override val language = "Langue"
    override val languageDesc = "Langue de l'application"
    override val secAppearance = "Apparence"
    override val secUnits = "Unités"
    override val secScanning = "Analyse"
    override val secSpeed = "Test de débit"
    override val secData = "Données"
    override val secAbout = "À propos"
    override val back = "Retour"
    override val catAppearanceDesc = "Thème, couleurs, police, langue, animations"
    override val catUnitsDesc = "Unités de signal, distance et débit"
    override val catScanningDesc = "Intervalle de scan, historique, bande par défaut"
    override val catSpeedDesc = "Serveur, durée, historique"
    override val catDataDesc = "Favoris et données enregistrées"
    override val catAboutDesc = "Version, licences, crédits, réinitialisation"
    override val secColors = "Couleurs"
    override val secLook = "Style et animations"
    override val reduceMotion = "Réduire les animations"
    override val reduceMotionDesc = "Animations plus calmes et plus courtes"
    override val compactCards = "Cartes réseau compactes"
    override val compactCardsDesc = "Masque la barre de signal et les étiquettes des cartes réseau"
    override val showVendor = "Afficher le fabricant"
    override val showVendorDesc = "Affiche l'étiquette du fabricant sur les cartes réseau"
    override val saveSpeedHistory = "Enregistrer l'historique des tests"
    override val saveSpeedHistoryDesc = "Garde les derniers résultats dans l'onglet Débit"
    override val defaultMap = "Fond de la carte thermique"
    override val defaultMapDesc = "Carte affichée derrière la carte thermique"
    override val licensesTitle = "Licences open source"
    override val licensesDesc = "Projets, bibliothèques, polices et données utilisés par Signalio"
    override val licensesIntro = "Signalio est un logiciel libre. Il repose sur les travaux open source ci-dessous ; chaque projet garde sa propre licence."
    override val licenseNoteMetrolist = "Les fichiers dérivés de Metrolist sont sous GPL-3.0 : Signalio est donc distribué dans son ensemble sous GPL-3.0."
    override val previewTitle = "Aperçu"
    override val previewBody = "Vos couleurs, formes et police"
    override val openSourceLibs = "Bibliothèques"
    override val dataAttribution = "Données et imagerie de carte"
    override val theme = "Thème"
    override val themeDesc = "Clair, sombre ou selon le système"
    override val dynamicColor = "Couleurs dynamiques"
    override val dynamicColorDesc = "Couleurs Material You tirées de votre fond d'écran (Android 12+)"
    override val paletteStyle = "Style de palette"
    override val paletteStyleDesc = "Façon de générer les couleurs à partir de l'accent"
    override val accentColor = "Couleur d'accent"
    override val accentDesc = "Utilisée si les couleurs dynamiques sont désactivées ou indisponibles"
    override val pureBlack = "Noir pur"
    override val pureBlackDesc = "Fond noir profond en mode sombre"
    override val font = "Police"
    override val fontDesc = "Police utilisée dans toute l'application"
    override val signalUnit = "Puissance du signal"
    override val distanceUnit = "Distance"
    override val distanceDesc = "Distance estimée jusqu'aux points d'accès"
    override val speedUnit = "Débit"
    override val scanInterval = "Intervalle d'analyse"
    override val scanIntervalDesc = "Android limite les analyses au premier plan (environ 4 toutes les 2 minutes)"
    override val showHidden = "Afficher les réseaux masqués"
    override val showHiddenDesc = "Réseaux qui ne diffusent pas leur nom"
    override val historyLength = "Longueur de l'historique"
    override val historyLengthDesc = "Mesures conservées pour le graphique temporel"
    override fun samples(n: Int) = "$n mesures"
    override val defaultBand = "Bande par défaut"
    override val defaultBandDesc = "Utilisée par le graphique et l'évaluation des canaux"
    override val testServer = "Serveur de test"
    override val testServerDesc = "Où le débit est mesuré"
    override val testDuration = "Durée du test"
    override val testDurationDesc = "Par phase (réception, envoi)"
    override fun seconds(n: Int) = "$n secondes"
    override val favoriteNetworks = "Réseaux favoris"
    override fun savedCount(n: Int) = if (n <= 1) "$n enregistré" else "$n enregistrés"
    override val license = "Licence"
    override val licenseDesc = "GPL-3.0 ou ultérieure. Basé sur WiFiAnalyzer et Metrolist."
    override val credits = "Crédits"
    override val creditsDesc = "Idées de la carte thermique : wifi-heatmapper et WaveScope (MIT). Polices : Inter, Maple Mono (OFL)."
    override val resetSettings = "Réinitialiser les réglages"
    override val resetSettingsDesc = "Rétablir toutes les valeurs par défaut"
    override val resetTitle = "Réinitialiser les réglages ?"
    override val resetBody = "Tous les réglages reviennent à leurs valeurs par défaut."
    override val clearFavTitle = "Effacer les favoris ?"
    override val clearFavBody = "Tous les réseaux favoris seront supprimés."
    override val backupTitle = "Sauvegarde"
    override val backupDesc = ""
    override val exportBackup = "Exporter les réglages"
    override val exportBackupDesc = "Enregistrer réglages et favoris dans un fichier"
    override val importBackup = "Importer les réglages"
    override val importBackupDesc = "Restaurer depuis une sauvegarde Signalio"
    override val includeHistory = "Inclure l'historique des tests"
    override val includeHistoryDesc = "Ajouter les tests de débit passés à la sauvegarde"
    override val clearSpeedHistory = "Historique des tests de débit"
    override val clearSpeedHistoryDesc = "Supprimer tous les résultats enregistrés"
    override val clearSpeedTitle = "Effacer l'historique ?"
    override val clearSpeedBody = "Tous les résultats de tests de débit seront supprimés."
    override val importDoneTitle = "Réglages restaurés"
    override val importFailTitle = "Échec de l'import"
    override val importFailBody = "Ce fichier n'est pas une sauvegarde Signalio valide."
    override fun importDoneBody(n: Int) = "$n valeurs restaurées."
    override fun themeModeLabel(m: ThemeMode) = when (m) {
        ThemeMode.SYSTEM -> "Selon le système"
        ThemeMode.LIGHT -> "Clair"
        ThemeMode.DARK -> "Sombre"
    }
    override fun paletteLabel(p: ThemePaletteStyle) = when (p) {
        ThemePaletteStyle.TONAL_SPOT -> "Teinte tonale"
        ThemePaletteStyle.VIBRANT -> "Vibrant"
        ThemePaletteStyle.EXPRESSIVE -> "Expressif"
        ThemePaletteStyle.RAINBOW -> "Arc-en-ciel"
        ThemePaletteStyle.FRUIT_SALAD -> "Salade de fruits"
        ThemePaletteStyle.MONOCHROME -> "Monochrome"
        ThemePaletteStyle.NEUTRAL -> "Neutre"
        ThemePaletteStyle.CONTENT -> "Contenu"
    }
    override fun fontLabel(f: FontOption) = if (f == FontOption.SYSTEM) "Police du système" else f.label
    override fun signalUnitLabel(u: SignalUnit) = if (u == SignalUnit.DBM) "dBm" else "Pourcentage"
    override fun distanceUnitLabel(u: DistanceUnit) = if (u == DistanceUnit.METERS) "Mètres" else "Pieds"
    override fun speedUnitLabel(u: SpeedUnit) = if (u == SpeedUnit.MBPS) "Mégabits par seconde (Mb/s)" else "Mégaoctets par seconde (Mo/s)"
    override fun languageLabel(l: AppLanguage) = when (l) {
        AppLanguage.SYSTEM -> "Selon le système"
        AppLanguage.ENGLISH -> "English"
        AppLanguage.FRENCH -> "Français"
    }
}

val LocalStrings = staticCompositionLocalOf<Strings> { EnStrings }
