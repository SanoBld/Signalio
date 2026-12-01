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
import app.signalio.data.device.AdapterType
import app.signalio.data.device.DeviceField
import app.signalio.data.device.DeviceSectionKind
import app.signalio.data.prefs.AppLanguage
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
    /** True for right-to-left languages (the layout direction is mirrored). */
    val isRtl: Boolean get() = false
    val sessionRecord: String
    val refreshInstant: String
    val refreshHeavy: String
    val pauseBackground: String
    val pauseBackgroundDesc: String
    val infoRefresh: String
    val infoPauseBg: String
    val infoDynamicColor: String
    val infoHistory: String
    val infoCountry: String
    val infoAlertThreshold: String
    val infoDefaultBand: String
    val infoStrength: String
    val infoQuality: String
    val infoDistance: String
    val infoVendor: String
    val infoSecurity: String
    val infoStandard: String
    val infoChannel: String
    val infoCenterFreq: String
    val infoFreqRange: String
    val infoWidth: String
    val infoOnChannel: String
    val infoOverlap: String
    val infoStd: String
    val infoAuth: String
    val infoEncryption: String
    val infoWps: String

    fun refreshValue(sec: Int): String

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

    fun strongest(
        ssid: String,
        signal: String,
    ): String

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

    fun txRx(
        tx: Int,
        rx: Int,
    ): String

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

    fun selectedInfo(
        ssid: String,
        dbm: Int,
        ch: Int,
        width: Int,
    ): String

    fun bestChannel(
        ch: Int,
        aps: Int,
        score: Float,
    ): String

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

    // Updates
    val secUpdates: String

    // Diagnostics tools: latency, comparison, connection log
    val viewList: String
    val viewCompare: String
    val viewJournal: String
    val viewSpeed: String
    val viewLatency: String
    val latGateway: String
    val latGatewayDesc: String
    val latInternet: String
    val latInternetDesc: String
    val latStart: String
    val latStop: String
    val latClear: String
    val latLast: String
    val latAvg: String
    val latJitter: String
    val latLoss: String
    val latMinMax: String
    val latNoGateway: String
    val latIdle: String
    val latHint: String

    fun latGrade(g: app.signalio.data.latency.LatencyGrade): String

    fun latSamples(n: Int): String

    val cmpTake: String
    val cmpRetake: String
    val cmpClear: String
    val cmpIntro: String

    fun cmpReference(
        date: String,
        count: Int,
    ): String

    val cmpAveraged: String
    val cmpMean: String
    val cmpConnected: String
    val cmpNew: String
    val cmpGone: String
    val cmpCommon: String
    val cmpExport: String
    val cmpWaiting: String
    val jrnIntro: String
    val jrnEmpty: String
    val jrnClear: String
    val jrnExport: String

    fun jrnCount(n: Int): String

    fun jrnEvent(e: app.signalio.data.journal.JournalEvent): String

    val catUpdatesDesc: String
    val updInstalled: String
    val updLatest: String
    val updChecking: String
    val updUpToDate: String
    val updNoRelease: String
    val updFailed: String
    val updRateLimited: String

    fun updAvailable(version: String): String

    val updCheckNow: String

    fun updDownload(platform: String): String

    val updOpenReleases: String
    val updSkip: String
    val updSkipped: String
    val updUnskip: String
    val updLater: String
    val updDetails: String
    val updNotes: String
    val updNoAsset: String
    val updHowToAndroid: String
    val updHowToDesktop: String
    val updAuto: String
    val updAutoDesc: String
    val updPrerelease: String
    val updPrereleaseDesc: String
    val updNotify: String
    val updNotifyDesc: String

    fun updLastCheck(time: String): String

    val updNotifText: String
    val updPrereleaseTag: String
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
    override val refreshInstant = "Instant"
    override val refreshHeavy = "Fast refresh uses more battery and processor time"
    override val pauseBackground = "Pause when not visible"
    override val pauseBackgroundDesc = "Stops scanning while the app is minimized or in the background"
    override val infoRefresh = "Each refresh asks the Wi-Fi adapter for the list of nearby networks. \"Instant\" starts a new scan as soon as the previous one ends (at most 4 per second), so the real limit is the platform, not the app.\n\nAndroid: an app in the foreground may start about 4 scans every 2 minutes. Faster requests are ignored and the app only receives the results the system already has. On Android 10 and later, Developer options › Wi-Fi scan throttling lifts this limit.\n\nWindows: the system only updates its network list periodically (usually every few seconds), so refreshing faster mostly returns the same data.\n\nLinux (NetworkManager): every refresh forces a new radio scan, which can briefly disturb your connection.\n\nA high rate keeps the processor and the Wi-Fi radio busy. For long sessions, 5 seconds or more is a good compromise."
    override val infoPauseBg = "On desktop, nothing is scanned while the window is minimized, so no system command is launched and the radio is left alone. On Android, nothing is scanned once the app leaves the screen. Scanning resumes as soon as you come back.\n\nTurn this off to keep recording while the window is minimized. Android throttles background scans heavily anyway, so you will get very few results there."
    override val infoDynamicColor = "Android 12 and later: colors follow your wallpaper (Material You).\nWindows, macOS, GNOME and KDE: colors follow the system accent color. It is read when the app starts and each time the window regains focus, so a change in the system settings is picked up when you come back to the app.\n\nIf the system accent cannot be read (for example on another Linux desktop), the accent color chosen below is used."
    override val infoHistory = "Number of scans kept in memory for the time graph and the signal statistics. The duration covered depends on the refresh rate: 120 samples at 1 s is 2 minutes, at 5 s it is 10 minutes."
    override val infoCountry = "The regulatory domain defines which channels and maximum transmit powers are legal. Signalio only uses it to filter the channels it suggests; it does not change any setting of your Wi-Fi adapter or router. The data is indicative: check the rules of your local regulator."
    override val infoAlertThreshold = "Compared with the RSSI (received signal strength) of the network you are connected to, in dBm. Around −50 dBm is excellent, −67 dBm is the usual minimum for video calls and streaming, and below −80 dBm the connection becomes unreliable."
    override val infoDefaultBand = "Band shown first in the channel graph and rating.\n2.4 GHz: longest range, but crowded.\n5 GHz: faster, shorter range.\n6 GHz: Wi-Fi 6E / 7, least congested, needs compatible hardware."
    override val infoStrength = "RSSI (Received Signal Strength Indicator) in dBm, a logarithmic power scale that is always negative: the closer to 0, the stronger. Every 3 dB lost halves the received power.\n\nThe percentage is 2 × (dBm + 100), limited to 0–100%. It is a simple approximation: manufacturers use their own scales.\n\nOn Windows the system only gives a quality percentage, which Signalio converts to dBm with quality / 2 − 100. Treat that value as approximate."
    override val infoQuality = "Rating based on the RSSI alone: excellent from −55 dBm, good from −66, fair from −77, weak from −88, very weak below. The real quality also depends on noise and interference, which most adapters do not report."
    override val infoDistance = "Estimated from the signal and the frequency with the free-space path loss model. Walls, furniture and the antenna orientation change the result a lot: read it as an order of magnitude, not as a measurement."
    override val infoVendor = "Deduced from the first 3 bytes of the BSSID (OUI), which the IEEE assigns to chip and device manufacturers. It names the maker of the radio, not always the brand of the box. Private (randomized) addresses have no vendor."
    override val infoSecurity = "Protection advertised by the access point. WPA3 (SAE) is the most secure, WPA2 with AES is still fine, WPA and WEP are broken, and \"Open\" means no encryption at all. The raw capabilities string reported by the adapter is shown under the name."
    override val infoStandard = "IEEE 802.11 generation: 802.11n is Wi-Fi 4, ac is Wi-Fi 5, ax is Wi-Fi 6 / 6E and be is Wi-Fi 7. Recent generations are faster and cope better with crowded places, but your device has to support them as well."
    override val infoChannel = "A channel is a numbered slice of a band, with a fixed frequency: channel 6 is 2437 MHz, channel 36 is 5180 MHz. Neighbouring networks should use different channels."
    override val infoCenterFreq = "Middle of the frequency range used by the network. With 40 MHz or wider channels it differs from the frequency of the primary channel."
    override val infoFreqRange = "Spectrum used by the network: center frequency ± half of the width. Two networks interfere when their ranges overlap."
    override val infoWidth = "Channel width: 20, 40, 80 or 160 MHz. A wider channel is faster but uses more spectrum, so it overlaps more and tolerates interference less. On 2.4 GHz, 20 MHz is usually the best choice."
    override val infoOnChannel = "Other access points on the same channel. They share the airtime: only one device can talk at a time, which lowers the speed for everyone."
    override val infoOverlap = "Access points on nearby channels. On 2.4 GHz, channels are 5 MHz apart but 20 MHz wide, so channels less than 5 apart partly overlap (only 1, 6 and 11 are fully separate). Partial overlap causes interference, which is worse than sharing a channel. In 5 and 6 GHz, 20 MHz channels do not overlap."
    override val infoStd = "Standard deviation of the signal over the recorded history. A low value (under 3 dB) means a stable link; a high value points to movement, interference or a marginal signal."
    override val infoAuth = "How devices prove their identity: PSK is a shared password, SAE is the WPA3 password exchange (protected against offline guessing), EAP / 802.1X uses individual accounts (company networks)."
    override val infoEncryption = "Cipher protecting the traffic: CCMP (AES) is the standard and secure choice, GCMP is used by WPA3 and recent standards, TKIP is obsolete."
    override val infoWps = "Wi-Fi Protected Setup lets devices join with a button or a PIN. The PIN method has known weaknesses, so turning WPS off on the router is recommended."

    override fun refreshValue(sec: Int) =
        when {
            sec <= 0 -> "Instant"
            sec < 60 -> "$sec s"
            sec % 60 == 0 -> "${sec / 60} min"
            else -> "${sec / 60} min ${sec % 60} s"
        }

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

    override fun deviceValue(v: String) =
        when (v) {
            "Charging" -> "Charging"
            "Discharging" -> "Discharging"
            "Full" -> "Full"
            "Not charging" -> "Not charging"
            "Supported" -> "Supported"
            "Not supported" -> "Not supported"
            else -> v
        }

    override fun deviceSection(k: DeviceSectionKind) =
        when (k) {
            DeviceSectionKind.SYSTEM -> "System"
            DeviceSectionKind.PROCESSOR -> "Processor"
            DeviceSectionKind.GRAPHICS -> "Graphics"
            DeviceSectionKind.MEMORY -> "Memory"
            DeviceSectionKind.STORAGE -> "Storage"
            DeviceSectionKind.DISPLAY -> "Display"
            DeviceSectionKind.BATTERY -> "Battery"
            DeviceSectionKind.NETWORK -> "Wi-Fi capabilities"
        }

    override fun deviceField(f: DeviceField) =
        when (f) {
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

    override fun adapterType(a: AdapterType) =
        when (a) {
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

    override fun tab(t: Tab) =
        when (t) {
            Tab.Networks -> "Networks"
            Tab.Channels -> "Channels"
            Tab.Heatmap -> "Heatmap"
            Tab.Speed -> "Speed"
            Tab.Settings -> "Settings"
        }

    override val networksNearby = "networks nearby"

    override fun strongest(
        ssid: String,
        signal: String,
    ) = "Strongest: $ssid ($signal)"

    override val noMatch = "No network matches this filter."
    override val insightsTitle = "Insights"
    override val warning = "Warning"

    override fun insightTitle(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "Open network: ${i.a}"
            InsightKind.WEAK_SECURITY -> "Weak security: ${i.a}"
            InsightKind.WEAK_CONNECTION -> "Weak connection"
            InsightKind.CROWDED -> "Crowded channel"
            InsightKind.OVERLAP -> "Overlapping channel"
            InsightKind.HIDDEN -> "Hidden networks"
            InsightKind.MULTIBAND -> "Multi-band networks"
        }

    override fun insightDetail(i: Insight) =
        when (i.kind) {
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

    override fun txRx(
        tx: Int,
        rx: Int,
    ) = "$tx up / $rx down Mbps"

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

    override fun selectedInfo(
        ssid: String,
        dbm: Int,
        ch: Int,
        width: Int,
    ) = "$ssid - $dbm dBm - channel $ch - $width MHz"

    override fun bestChannel(
        ch: Int,
        aps: Int,
        score: Float,
    ) = "Best channel: $ch ($aps AP, score ${score.r1()})"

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

    override fun dataSize(bytes: Long) =
        if (bytes >=
            1_000_000_000L
        ) {
            "${(bytes / 1e8).toFloat().div(10f).r1()} GB"
        } else {
            "${(bytes / 1e6).toFloat().r1()} MB"
        }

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
    override val secUpdates = "Updates"
    override val viewList = "List"
    override val viewCompare = "Compare"
    override val viewJournal = "Log"
    override val viewSpeed = "Speed"
    override val viewLatency = "Latency"
    override val latGateway = "Router"
    override val latGatewayDesc = "Between this device and the router"
    override val latInternet = "Internet"
    override val latInternetDesc = "From this device to the Internet"
    override val latStart = "Start"
    override val latStop = "Stop"
    override val latClear = "Clear"
    override val latLast = "Last"
    override val latAvg = "Average"
    override val latJitter = "Jitter"
    override val latLoss = "Loss"
    override val latMinMax = "Min / max"
    override val latNoGateway = "Router address not found"
    override val latIdle = "Start the measurement to follow latency continuously."
    override val latHint = "One ping per second to the router and to the Internet. If only the Internet line is bad, the router or the provider is to blame; if both are, it is the Wi-Fi."
    override val cmpTake = "Take reference"
    override val cmpRetake = "Take again"
    override val cmpClear = "Clear"
    override val cmpIntro = "Save the current state, change something (router position, channel, antenna), then come back: the change of every network shows up."
    override val cmpAveraged = "Average of the last 5 scans"
    override val cmpMean = "Mean change"
    override val cmpConnected = "Your network"
    override val cmpNew = "New"
    override val cmpGone = "Gone"
    override val cmpCommon = "In both"
    override val cmpExport = "Export as CSV"
    override val cmpWaiting = "Waiting for scans…"
    override val jrnIntro = "Connection events of this session: access point changes, disconnections, weak signal. The log only runs while the app is scanning."
    override val jrnEmpty = "Nothing to report yet."
    override val jrnClear = "Clear"
    override val jrnExport = "Export as CSV"

    override fun latGrade(g: app.signalio.data.latency.LatencyGrade) =
        when (g) {
            app.signalio.data.latency.LatencyGrade.EXCELLENT -> "Excellent"
            app.signalio.data.latency.LatencyGrade.GOOD -> "Good"
            app.signalio.data.latency.LatencyGrade.FAIR -> "Fair"
            app.signalio.data.latency.LatencyGrade.POOR -> "Poor"
        }

    override fun latSamples(n: Int) = if (n == 1) "1 probe" else "$n probes"

    override fun cmpReference(
        date: String,
        count: Int,
    ) = "Reference of $date · $count networks"

    override fun jrnCount(n: Int) = if (n == 1) "1 event" else "$n events"

    override fun jrnEvent(e: app.signalio.data.journal.JournalEvent) =
        when (e.kind) {
            app.signalio.data.journal.JournalKind.CONNECTED -> "Connected to ${e.ssid}"
            app.signalio.data.journal.JournalKind.DISCONNECTED -> "Disconnected from ${e.ssid}"
            app.signalio.data.journal.JournalKind.ROAMED -> "Moved to another access point of ${e.ssid}"
            app.signalio.data.journal.JournalKind.CHANNEL_CHANGED -> "${e.ssid} moved from channel ${e.from} to ${e.channel}"
            app.signalio.data.journal.JournalKind.SIGNAL_LOW -> "Weak signal on ${e.ssid}"
            app.signalio.data.journal.JournalKind.SIGNAL_OK -> "Signal back to normal on ${e.ssid}"
        }

    override val catUpdatesDesc = "New versions, notifications"
    override val updInstalled = "Installed version"
    override val updLatest = "Latest version"
    override val updChecking = "Checking for updates…"
    override val updUpToDate = "Signalio is up to date"
    override val updNoRelease = "No version has been published yet"
    override val updFailed = "Could not reach GitHub. Check your connection and try again."
    override val updRateLimited = "GitHub is limiting requests from this network. Try again in an hour."

    override fun updAvailable(version: String) = "Signalio $version is available"

    override val updCheckNow = "Check now"

    override fun updDownload(platform: String) = "Download for $platform"

    override val updOpenReleases = "See all versions"
    override val updSkip = "Skip this version"
    override val updSkipped = "You skipped this version: no banner or notification for it."
    override val updUnskip = "Show it again"
    override val updLater = "Later"
    override val updDetails = "Details"
    override val updNotes = "What's new"
    override val updNoAsset = "No installer for this system in this release: open the release page."
    override val updHowToAndroid = "The APK downloads in your browser. Install it over the current app: your settings and history are kept."
    override val updHowToDesktop = "Run the installer: it replaces the current version and keeps your settings."
    override val updAuto = "Check automatically"
    override val updAutoDesc = "At launch, then every 12 hours. One small request to GitHub, nothing in the background."
    override val updPrerelease = "Beta versions"
    override val updPrereleaseDesc = "Also offer pre-releases"
    override val updNotify = "System notification"
    override val updNotifyDesc = "Notify once per new version, even when the app is in the background"

    override fun updLastCheck(time: String) = "Last check: $time"

    override val updNotifText = "Click to download the update."
    override val updPrereleaseTag = "Beta"
    override val back = "Back"
    override val catAppearanceDesc = "Theme, colors, font, language, motion"
    override val catUnitsDesc = "Signal, distance and speed units"
    override val catScanningDesc = "Refresh rate, history, default band"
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
    override val dynamicColor = "System colors"
    override val dynamicColorDesc = "Colors from your wallpaper (Android) or your system accent color (Windows, macOS, Linux)"
    override val paletteStyle = "Palette style"
    override val paletteStyleDesc = "How colors are generated from the accent"
    override val accentColor = "Accent color"
    override val accentDesc = "Used when system colors are off or unavailable"
    override val pureBlack = "Pure black"
    override val pureBlackDesc = "True black background in dark mode"
    override val font = "Font"
    override val fontDesc = "Typeface used across the app"
    override val signalUnit = "Signal strength"
    override val distanceUnit = "Distance"
    override val distanceDesc = "Estimated distance to access points"
    override val speedUnit = "Speed"
    override val scanInterval = "Refresh rate"
    override val scanIntervalDesc = "How often nearby networks are scanned again"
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

    override fun themeModeLabel(m: ThemeMode) =
        when (m) {
            ThemeMode.SYSTEM -> "System default"
            ThemeMode.LIGHT -> "Light"
            ThemeMode.DARK -> "Dark"
        }

    override fun paletteLabel(p: ThemePaletteStyle) =
        when (p) {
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

    override fun speedUnitLabel(u: SpeedUnit) =
        if (u ==
            SpeedUnit.MBPS
        ) {
            "Megabits per second (Mbps)"
        } else {
            "Megabytes per second (MB/s)"
        }

    override fun languageLabel(l: AppLanguage) =
        when (l) {
            AppLanguage.SYSTEM -> "System default"
            else -> l.nativeName()
        }
}

object FrStrings : Strings {
    override val refreshInstant = "Instantané"
    override val refreshHeavy = "Une actualisation rapide consomme plus de batterie et de processeur"
    override val pauseBackground = "Pause quand l'app n'est pas visible"
    override val pauseBackgroundDesc = "Arrête l'analyse quand l'app est réduite ou en arrière-plan"
    override val infoRefresh = "À chaque actualisation, l'app demande à la carte Wi-Fi la liste des réseaux à proximité. « Instantané » relance une analyse dès que la précédente est terminée (4 par seconde au maximum) : la vraie limite vient donc du système, pas de l'app.\n\nAndroid : une app au premier plan peut lancer environ 4 analyses toutes les 2 minutes. Les demandes plus rapides sont ignorées et l'app ne reçoit que les résultats déjà connus du système. Sur Android 10 et plus, Options pour les développeurs › Limitation de l'analyse Wi-Fi lève cette contrainte.\n\nWindows : le système ne met à jour sa liste de réseaux que périodiquement (en général toutes les quelques secondes), donc actualiser plus vite renvoie surtout les mêmes données.\n\nLinux (NetworkManager) : chaque actualisation force une nouvelle analyse radio, ce qui peut perturber brièvement la connexion.\n\nUne fréquence élevée occupe en permanence le processeur et la radio Wi-Fi. Pour de longues sessions, 5 secondes ou plus est un bon compromis."
    override val infoPauseBg = "Sur ordinateur, rien n'est analysé tant que la fenêtre est réduite : aucune commande système n'est lancée et la radio est laissée tranquille. Sur Android, rien n'est analysé quand l'app quitte l'écran. L'analyse reprend dès votre retour.\n\nDésactivez cette option pour continuer l'enregistrement fenêtre réduite. Android limite de toute façon fortement les analyses en arrière-plan : vous y obtiendrez très peu de résultats."
    override val infoDynamicColor = "Android 12 et plus : les couleurs suivent votre fond d'écran (Material You).\nWindows, macOS, GNOME et KDE : les couleurs suivent la couleur d'accentuation du système. Elle est lue au démarrage puis à chaque fois que la fenêtre reprend le focus, donc un changement dans les réglages du système est pris en compte à votre retour dans l'app.\n\nSi la couleur du système est illisible (par exemple sur un autre bureau Linux), la couleur d'accent choisie plus bas est utilisée."
    override val infoHistory = "Nombre d'analyses gardées en mémoire pour le graphique temporel et les statistiques du signal. La durée couverte dépend de la fréquence d'actualisation : 120 mesures à 1 s font 2 minutes, à 5 s elles font 10 minutes."
    override val infoCountry = "Le domaine réglementaire définit les canaux et les puissances d'émission maximales autorisés. Signalio s'en sert uniquement pour filtrer les canaux qu'il suggère ; il ne modifie aucun réglage de votre carte Wi-Fi ni de votre box. Les données sont indicatives : vérifiez les règles de votre régulateur local."
    override val infoAlertThreshold = "Comparé au RSSI (puissance du signal reçu) du réseau auquel vous êtes connecté, en dBm. Autour de −50 dBm, c'est excellent ; −67 dBm est le minimum habituel pour les appels vidéo et le streaming ; sous −80 dBm, la connexion devient peu fiable."
    override val infoDefaultBand = "Bande affichée en premier dans le graphique et l'évaluation des canaux.\n2,4 GHz : meilleure portée, mais très encombrée.\n5 GHz : plus rapide, portée plus courte.\n6 GHz : Wi-Fi 6E / 7, la moins encombrée, nécessite un matériel compatible."
    override val infoStrength = "RSSI (Received Signal Strength Indicator) en dBm : une échelle de puissance logarithmique toujours négative, plus on est proche de 0, plus le signal est fort. Chaque perte de 3 dB divise la puissance reçue par deux.\n\nLe pourcentage vaut 2 × (dBm + 100), limité à 0–100 %. C'est une approximation simple : chaque fabricant utilise sa propre échelle.\n\nSous Windows, le système ne donne qu'un pourcentage de qualité, que Signalio convertit en dBm avec qualité / 2 − 100. Cette valeur est approximative."
    override val infoQuality = "Évaluation fondée sur le seul RSSI : excellent à partir de −55 dBm, bon à partir de −66, moyen à partir de −77, faible à partir de −88, très faible en dessous. La qualité réelle dépend aussi du bruit et des interférences, que la plupart des cartes ne remontent pas."
    override val infoDistance = "Estimée à partir du signal et de la fréquence avec le modèle d'affaiblissement en espace libre. Les murs, les meubles et l'orientation de l'antenne changent beaucoup le résultat : lisez-la comme un ordre de grandeur, pas comme une mesure."
    override val infoVendor = "Déduit des 3 premiers octets du BSSID (OUI), attribués par l'IEEE aux fabricants de puces et d'appareils. Il désigne le fabricant de la radio, pas toujours la marque du boîtier. Les adresses privées (aléatoires) n'ont pas de fabricant."
    override val infoSecurity = "Protection annoncée par le point d'accès. WPA3 (SAE) est la plus sûre, WPA2 avec AES reste correcte, WPA et WEP sont cassés, et « Ouvert » signifie aucun chiffrement. La chaîne de capacités brute fournie par la carte s'affiche sous le nom."
    override val infoStandard = "Génération IEEE 802.11 : 802.11n correspond au Wi-Fi 4, ac au Wi-Fi 5, ax au Wi-Fi 6 / 6E et be au Wi-Fi 7. Les générations récentes sont plus rapides et gèrent mieux les lieux encombrés, mais votre appareil doit aussi les prendre en charge."
    override val infoChannel = "Un canal est une tranche numérotée d'une bande, à fréquence fixe : le canal 6 est à 2437 MHz, le canal 36 à 5180 MHz. Des réseaux voisins devraient utiliser des canaux différents."
    override val infoCenterFreq = "Milieu de la plage de fréquences utilisée par le réseau. Avec des canaux de 40 MHz ou plus, elle diffère de la fréquence du canal principal."
    override val infoFreqRange = "Spectre utilisé par le réseau : fréquence centrale ± la moitié de la largeur. Deux réseaux se gênent quand leurs plages se chevauchent."
    override val infoWidth = "Largeur du canal : 20, 40, 80 ou 160 MHz. Un canal plus large est plus rapide mais occupe plus de spectre : il chevauche davantage et supporte moins bien les interférences. En 2,4 GHz, 20 MHz est généralement le meilleur choix."
    override val infoOnChannel = "Autres points d'accès sur le même canal. Ils se partagent le temps d'antenne : un seul appareil peut parler à la fois, ce qui réduit le débit de tous."
    override val infoOverlap = "Points d'accès sur des canaux proches. En 2,4 GHz, les canaux sont espacés de 5 MHz mais larges de 20 MHz : deux canaux distants de moins de 5 se chevauchent en partie (seuls 1, 6 et 11 sont totalement séparés). Un chevauchement partiel crée des interférences, pire que de partager un même canal. En 5 et 6 GHz, les canaux de 20 MHz ne se chevauchent pas."
    override val infoStd = "Écart type du signal sur l'historique enregistré. Une valeur faible (moins de 3 dB) indique une liaison stable ; une valeur élevée révèle un déplacement, des interférences ou un signal limite."
    override val infoAuth = "Façon dont les appareils prouvent leur identité : PSK est un mot de passe partagé, SAE est l'échange de mot de passe de WPA3 (protégé contre les essais hors ligne), EAP / 802.1X utilise des comptes individuels (réseaux d'entreprise)."
    override val infoEncryption = "Chiffrement qui protège le trafic : CCMP (AES) est le choix standard et sûr, GCMP est utilisé par WPA3 et les normes récentes, TKIP est obsolète."
    override val infoWps = "Le WPS (Wi-Fi Protected Setup) permet d'associer un appareil avec un bouton ou un code PIN. La méthode par PIN a des failles connues : il est recommandé de désactiver le WPS sur la box."

    override fun refreshValue(sec: Int) =
        when {
            sec <= 0 -> "Instantané"
            sec < 60 -> "$sec s"
            sec % 60 == 0 -> "${sec / 60} min"
            else -> "${sec / 60} min ${sec % 60} s"
        }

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

    override fun deviceValue(v: String) =
        when (v) {
            "Charging" -> "En charge"
            "Discharging" -> "Sur batterie"
            "Full" -> "Pleine"
            "Not charging" -> "Ne charge pas"
            "Supported" -> "Pris en charge"
            "Not supported" -> "Non pris en charge"
            else -> v
        }

    override fun deviceSection(k: DeviceSectionKind) =
        when (k) {
            DeviceSectionKind.SYSTEM -> "Système"
            DeviceSectionKind.PROCESSOR -> "Processeur"
            DeviceSectionKind.GRAPHICS -> "Graphismes"
            DeviceSectionKind.MEMORY -> "Mémoire"
            DeviceSectionKind.STORAGE -> "Stockage"
            DeviceSectionKind.DISPLAY -> "Écran"
            DeviceSectionKind.BATTERY -> "Batterie"
            DeviceSectionKind.NETWORK -> "Capacités Wi-Fi"
        }

    override fun deviceField(f: DeviceField) =
        when (f) {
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

    override fun adapterType(a: AdapterType) =
        when (a) {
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

    override fun tab(t: Tab) =
        when (t) {
            Tab.Networks -> "Réseaux"
            Tab.Channels -> "Canaux"
            Tab.Heatmap -> "Carte"
            Tab.Speed -> "Débit"
            Tab.Settings -> "Réglages"
        }

    override val networksNearby = "réseaux à proximité"

    override fun strongest(
        ssid: String,
        signal: String,
    ) = "Le plus fort : $ssid ($signal)"

    override val noMatch = "Aucun réseau ne correspond à ce filtre."
    override val insightsTitle = "Diagnostic"
    override val warning = "Attention"

    override fun insightTitle(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "Réseau ouvert : ${i.a}"
            InsightKind.WEAK_SECURITY -> "Sécurité faible : ${i.a}"
            InsightKind.WEAK_CONNECTION -> "Connexion faible"
            InsightKind.CROWDED -> "Canal encombré"
            InsightKind.OVERLAP -> "Canal qui se chevauche"
            InsightKind.HIDDEN -> "Réseaux masqués"
            InsightKind.MULTIBAND -> "Réseaux multi-bandes"
        }

    override fun insightDetail(i: Insight) =
        when (i.kind) {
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

    override fun txRx(
        tx: Int,
        rx: Int,
    ) = "$tx émission / $rx réception Mb/s"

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

    override fun selectedInfo(
        ssid: String,
        dbm: Int,
        ch: Int,
        width: Int,
    ) = "$ssid - $dbm dBm - canal $ch - $width MHz"

    override fun bestChannel(
        ch: Int,
        aps: Int,
        score: Float,
    ) = "Meilleur canal : $ch ($aps PA, note ${score.r1()})"

    override fun channelN(ch: Int) = "Can. $ch"

    override fun apCount(n: Int) = "$n PA"

    override val hmNoGps = "Touchez le plan pour placer des mesures (pas de GPS sur cet appareil)."
    override val hmGpsOff = "La localisation est désactivée ou refusée. Touchez le plan pour placer les mesures à la main."
    override val hmWaiting = "En attente du GPS. Fonctionne mieux en extérieur ou dans de grands espaces dégagés."

    override fun hmReady(acc: Int) =
        "Précision GPS : +/- $acc m. Appuyez sur Enregistrer et marchez, ou touchez pour ajouter des points."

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

    override fun country(s: String) =
        when (s) {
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

    override fun dataSize(bytes: Long) =
        if (bytes >=
            1_000_000_000L
        ) {
            "${(bytes / 1e8).toFloat().div(10f).r1().replace('.', ',')} Go"
        } else {
            "${(bytes / 1e6).toFloat().r1().replace('.', ',')} Mo"
        }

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
    override val secUpdates = "Mises à jour"
    override val viewList = "Liste"
    override val viewCompare = "Comparer"
    override val viewJournal = "Journal"
    override val viewSpeed = "Débit"
    override val viewLatency = "Latence"
    override val latGateway = "Box / routeur"
    override val latGatewayDesc = "Entre cet appareil et la box"
    override val latInternet = "Internet"
    override val latInternetDesc = "De cet appareil jusqu'à Internet"
    override val latStart = "Démarrer"
    override val latStop = "Arrêter"
    override val latClear = "Effacer"
    override val latLast = "Dernier"
    override val latAvg = "Moyenne"
    override val latJitter = "Gigue"
    override val latLoss = "Pertes"
    override val latMinMax = "Min / max"
    override val latNoGateway = "Adresse de la box introuvable"
    override val latIdle = "Lancez la mesure pour suivre la latence en continu."
    override val latHint = "Un ping par seconde vers la box et vers Internet. Si seule la ligne Internet est mauvaise, la box ou le fournisseur est en cause ; si les deux le sont, c'est le Wi-Fi."
    override val cmpTake = "Prendre la référence"
    override val cmpRetake = "Reprendre"
    override val cmpClear = "Effacer"
    override val cmpIntro = "Enregistrez l'état actuel, changez quelque chose (position de la box, canal, antenne), puis revenez ici : l'écart de chaque réseau s'affiche."
    override val cmpAveraged = "Moyenne des 5 derniers scans"
    override val cmpMean = "Écart moyen"
    override val cmpConnected = "Votre réseau"
    override val cmpNew = "Nouveaux"
    override val cmpGone = "Disparus"
    override val cmpCommon = "Communs"
    override val cmpExport = "Exporter en CSV"
    override val cmpWaiting = "En attente de scans…"
    override val jrnIntro = "Les événements de connexion de cette session : changements de borne, coupures, signal faible. Le journal ne tourne que pendant que l'app scanne."
    override val jrnEmpty = "Rien à signaler pour l'instant."
    override val jrnClear = "Effacer"
    override val jrnExport = "Exporter en CSV"

    override fun latGrade(g: app.signalio.data.latency.LatencyGrade) =
        when (g) {
            app.signalio.data.latency.LatencyGrade.EXCELLENT -> "Excellente"
            app.signalio.data.latency.LatencyGrade.GOOD -> "Bonne"
            app.signalio.data.latency.LatencyGrade.FAIR -> "Moyenne"
            app.signalio.data.latency.LatencyGrade.POOR -> "Mauvaise"
        }

    override fun latSamples(n: Int) = if (n <= 1) "$n mesure" else "$n mesures"

    override fun cmpReference(
        date: String,
        count: Int,
    ) = "Référence du $date · $count réseaux"

    override fun jrnCount(n: Int) = if (n <= 1) "$n événement" else "$n événements"

    override fun jrnEvent(e: app.signalio.data.journal.JournalEvent) =
        when (e.kind) {
            app.signalio.data.journal.JournalKind.CONNECTED -> "Connecté à ${e.ssid}"
            app.signalio.data.journal.JournalKind.DISCONNECTED -> "Déconnecté de ${e.ssid}"
            app.signalio.data.journal.JournalKind.ROAMED -> "Passage sur une autre borne de ${e.ssid}"
            app.signalio.data.journal.JournalKind.CHANNEL_CHANGED -> "${e.ssid} passe du canal ${e.from} au canal ${e.channel}"
            app.signalio.data.journal.JournalKind.SIGNAL_LOW -> "Signal faible sur ${e.ssid}"
            app.signalio.data.journal.JournalKind.SIGNAL_OK -> "Signal revenu sur ${e.ssid}"
        }

    override val catUpdatesDesc = "Nouvelles versions, notifications"
    override val updInstalled = "Version installée"
    override val updLatest = "Dernière version"
    override val updChecking = "Recherche de mises à jour…"
    override val updUpToDate = "Signalio est à jour"
    override val updNoRelease = "Aucune version publiée pour le moment"
    override val updFailed = "Impossible de joindre GitHub. Vérifiez la connexion puis réessayez."
    override val updRateLimited = "GitHub limite les requêtes depuis ce réseau. Réessayez dans une heure."

    override fun updAvailable(version: String) = "Signalio $version est disponible"

    override val updCheckNow = "Rechercher maintenant"

    override fun updDownload(platform: String) = "Télécharger pour $platform"

    override val updOpenReleases = "Voir toutes les versions"
    override val updSkip = "Ignorer cette version"
    override val updSkipped = "Version ignorée : plus de bandeau ni de notification pour elle."
    override val updUnskip = "La réafficher"
    override val updLater = "Plus tard"
    override val updDetails = "Détails"
    override val updNotes = "Nouveautés"
    override val updNoAsset = "Pas d'installateur pour ce système dans cette version : ouvrez la page de la version."
    override val updHowToAndroid = "L'APK se télécharge dans le navigateur. Installez-le par-dessus l'app actuelle : réglages et historique sont conservés."
    override val updHowToDesktop = "Lancez l'installateur : il remplace la version actuelle et garde vos réglages."
    override val updAuto = "Recherche automatique"
    override val updAutoDesc = "Au démarrage puis toutes les 12 h. Une seule petite requête à GitHub, rien en arrière-plan."
    override val updPrerelease = "Versions bêta"
    override val updPrereleaseDesc = "Proposer aussi les pré-versions"
    override val updNotify = "Notification système"
    override val updNotifyDesc = "Prévenir une fois par nouvelle version, même app en arrière-plan"

    override fun updLastCheck(time: String) = "Dernière vérification : $time"

    override val updNotifText = "Cliquez pour télécharger la mise à jour."
    override val updPrereleaseTag = "Bêta"
    override val back = "Retour"
    override val catAppearanceDesc = "Thème, couleurs, police, langue, animations"
    override val catUnitsDesc = "Unités de signal, distance et débit"
    override val catScanningDesc = "Fréquence d'actualisation, historique, bande par défaut"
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
    override val dynamicColor = "Couleurs du système"
    override val dynamicColorDesc = "Couleurs de votre fond d'écran (Android) ou de la couleur d'accentuation du système (Windows, macOS, Linux)"
    override val paletteStyle = "Style de palette"
    override val paletteStyleDesc = "Façon de générer les couleurs à partir de l'accent"
    override val accentColor = "Couleur d'accent"
    override val accentDesc = "Utilisée si les couleurs du système sont désactivées ou indisponibles"
    override val pureBlack = "Noir pur"
    override val pureBlackDesc = "Fond noir profond en mode sombre"
    override val font = "Police"
    override val fontDesc = "Police utilisée dans toute l'application"
    override val signalUnit = "Puissance du signal"
    override val distanceUnit = "Distance"
    override val distanceDesc = "Distance estimée jusqu'aux points d'accès"
    override val speedUnit = "Débit"
    override val scanInterval = "Fréquence d'actualisation"
    override val scanIntervalDesc = "Fréquence à laquelle les réseaux à proximité sont analysés de nouveau"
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

    override fun themeModeLabel(m: ThemeMode) =
        when (m) {
            ThemeMode.SYSTEM -> "Selon le système"
            ThemeMode.LIGHT -> "Clair"
            ThemeMode.DARK -> "Sombre"
        }

    override fun paletteLabel(p: ThemePaletteStyle) =
        when (p) {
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

    override fun speedUnitLabel(u: SpeedUnit) =
        if (u ==
            SpeedUnit.MBPS
        ) {
            "Mégabits par seconde (Mb/s)"
        } else {
            "Mégaoctets par seconde (Mo/s)"
        }

    override fun languageLabel(l: AppLanguage) =
        when (l) {
            AppLanguage.SYSTEM -> "Selon le système"
            else -> l.nativeName()
        }
}

val LocalStrings = staticCompositionLocalOf<Strings> { EnStrings }
