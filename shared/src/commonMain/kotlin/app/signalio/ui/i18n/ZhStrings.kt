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

import app.signalio.core.util.Country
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

private fun Float.r1(): String = (round(this * 10f) / 10f).toString()

/** Chinese strings. Any member not overridden here falls back to English. */
object ZhStrings : Strings by EnStrings {
    override val accentColor = "强调色"
    override val accentDesc = "在系统颜色被关闭或不可用时使用"
    override val adapterConnected = "已连接"
    override val adapterDisconnected = "未连接"
    override val alertBelow = "连接低于你的提醒阈值"
    override val alertThreshold = "提醒阈值"
    override val alertsDesc = "连接低于阈值时通知"
    override val alertsTitle = "信号提醒"
    override val all = "全部"
    override val apsSameName = "同名接入点"
    override val authentication = "认证"
    override val avgSpeed = "平均"
    override val back = "返回"
    override val backupDesc = ""
    override val backupTitle = "备份"
    override val band = "频段"
    override val bandsUsed = "使用的频段"
    override val bestAlternative = "备选"
    override val bssid = "BSSID"
    override val cancel = "取消"
    override val catAboutDesc = "版本、许可证、致谢、重置"
    override val catAppearanceDesc = "主题、颜色、字体、语言、动画"
    override val catDataDesc = "收藏和已保存的数据"
    override val catDeviceDesc = "此设备的组件、系统和网络适配器"
    override val catScanningDesc = "刷新频率、历史记录、默认频段"
    override val catSpeedDesc = "服务器、时长、历史记录"
    override val catUnitsDesc = "信号、距离和速度单位"
    override val centerFreq = "中心频率"
    override val change = "更改"
    override val channel = "信道"
    override val channelShort = "信道"
    override val clearAction = "清除"
    override val clearFavBody = "所有收藏的网络都将被删除。"
    override val clearFavTitle = "清除收藏？"
    override val clearHistory = "清除历史记录"
    override val clearSpeedBody = "所有速度测试结果都将被删除。"
    override val clearSpeedHistory = "速度测试历史"
    override val clearSpeedHistoryDesc = "删除所有已保存的结果"
    override val clearSpeedTitle = "清除历史记录？"
    override val close = "关闭"
    override val compactCards = "紧凑的网络卡片"
    override val compactCardsDesc = "隐藏网络卡片上的信号条和标签"
    override val connectedPill = "已连接"
    override val connectionAtTest = "测试时的连接"
    override val connectionTitle = "连接"
    override val copied = "已复制"
    override val countryDesc = "决定你所在位置允许使用的 Wi-Fi 信道"
    override val countryNote = "数据来自 WiFiAnalyzer，仅供参考。法规会变化：请向当地主管部门核实。"
    override val countryTitle = "国家 / 地区"
    override val credits = "致谢"
    override val creditsDesc = "热力图灵感来自 wifi-heatmapper 和 WaveScope (MIT)。字体：Inter、Maple Mono (OFL)。"
    override val customServer = "自定义服务器"
    override val dataAttribution = "地图数据和图像"
    override val dataUsed = "已用流量"
    override val dateLabel = "日期"
    override val defaultBand = "默认频段"
    override val defaultBandDesc = "用于图表和信道评分"
    override val defaultMap = "热力图背景"
    override val defaultMapDesc = "显示在热力图后面的地图"
    override val deleteEntry = "删除此次测试"
    override val deviceLoading = "正在读取硬件信息…"
    override val deviceRefresh = "刷新"
    override val deviceShare = "复制或分享"
    override val deviceUnavailable = "此设备上无法获取硬件信息。"
    override val distanceDesc = "到接入点的估算距离"
    override val distanceUnit = "距离"
    override val dns = "DNS"
    override val done = "完成"
    override val download = "下载"
    override val downloadUrlLabel = "下载地址（一个大文件）"
    override val dynamicColor = "系统颜色"
    override val dynamicColorDesc = "来自壁纸的颜色 (Android) 或系统强调色 (Windows、macOS、Linux)"
    override val encryption = "加密"
    override val estDistance = "估算距离"
    override val exportBackup = "导出设置"
    override val exportBackupDesc = "将设置和收藏保存到文件"
    override val exportHistory = "导出历史记录"
    override val exportMenu = "分享和导出"
    override val exportPoints = "导出测量数据 (CSV)"
    override val favoriteNetworks = "收藏的网络"
    override val favorites = "收藏"
    override val filterSecurity = "安全性"
    override val filterStrength = "最低信号"
    override val font = "字体"
    override val fontDesc = "整个应用使用的字体"
    override val freqRange = "频率范围"
    override val frequency = "频率"
    override val gateway = "网关"
    override val hiddenNetwork = "(隐藏网络)"
    override val hintTapCurve = "点击曲线或名称以突出显示网络"
    override val historyEmpty = "你的结果会显示在这里。"
    override val historyLength = "历史长度"
    override val historyLengthDesc = "为时间图保留的测量次数"
    override val historyTitle = "历史记录"
    override val hmAps = "接入点"
    override val hmBestAp = "最佳接入点"
    override val hmChangePlan = "更换平面图"
    override val hmExportCsvAll = "导出测量数据 (CSV，所有接入点)"
    override val hmExportProject = "保存项目 (JSON)"
    override val hmExportSvg = "导出地图 (SVG)"
    override val hmGpsOff = "定位已关闭或被拒绝。点击平面图手动放置测量点。"
    override val hmHint = "双指缩放或滚动缩放，拖动以移动。"
    override val hmMetricAvg = "平均"
    override val hmMetricCov = "已覆盖"
    override val hmMetricMax = "最强"
    override val hmMetricMin = "最弱"
    override val hmNoGps = "点击平面图放置测量点（此设备没有 GPS）。"
    override val hmNoReadings = "暂未检测到接入点。"
    override val hmOpacity = "不透明度"
    override val hmOpenProject = "打开项目"
    override val hmPlan = "平面图"
    override val hmPlanInvalid = "无法读取此图片。"
    override val hmPlanWidth = "平面图宽度"
    override val hmPlanWidthDesc = "平面图的实际宽度（米），用于获得准确的距离和比例。"
    override val hmProjectInvalid = "此文件不是有效的 Signalio 热力图项目。"
    override val hmRemovePlan = "移除平面图"
    override val hmShareSummary = "分享摘要"
    override val hmTapToMeasure = "点击平面图上你所在的位置进行测量。长按某个点可将其删除。"
    override val hmThreshold = "覆盖阈值"
    override val hmViewCoverage = "覆盖"
    override val hmViewSignal = "信号"
    override val hmWaiting = "正在等待 GPS。在户外或开阔的大空间中效果更好。"
    override val hmZoomReset = "重置视图"
    override val importBackup = "导入设置"
    override val importBackupDesc = "从 Signalio 备份中恢复"
    override val importDoneTitle = "设置已恢复"
    override val importFailBody = "此文件不是有效的 Signalio 备份。"
    override val importFailTitle = "导入失败"
    override val includeHistory = "包含测试历史"
    override val includeHistoryDesc = "将过去的速度测试加入备份"
    override val infoAlertThreshold = "与你当前连接网络的 RSSI（接收信号强度）比较，单位为 dBm。约 −50 dBm 为极佳；−67 dBm 是视频通话和流媒体的通常最低要求；低于 −80 dBm 时连接不稳定。"
    override val infoAuth = "设备证明身份的方式：PSK 是共享密码，SAE 是 WPA3 的密码交换（可防离线猜测），EAP / 802.1X 使用个人账户（企业网络）。"
    override val infoCenterFreq = "网络所用频率范围的中点。信道宽度为 40 MHz 或更高时，它与主信道的频率不同。"
    override val infoChannel = "信道是频段中带编号的一段固定频率：6 号信道为 2437 MHz，36 号信道为 5180 MHz。相邻的网络应使用不同的信道。"
    override val infoCountry = "监管域决定了哪些信道和最大发射功率是合法的。Signalio 仅用它来过滤建议的信道；它不会修改你的 Wi-Fi 网卡或路由器的任何设置。数据仅供参考：请查阅当地监管机构的规定。"
    override val infoDefaultBand = "在信道图和评分中最先显示的频段。\n2.4 GHz：覆盖范围最广，但非常拥挤。\n5 GHz：更快，覆盖范围较短。\n6 GHz：Wi-Fi 6E / 7，最不拥挤，需要兼容的硬件。"
    override val infoDistance = "根据信号和频率，用自由空间路径损耗模型估算。墙壁、家具和天线朝向会大幅影响结果：请把它当作数量级参考，而不是测量值。"
    override val infoDynamicColor = "Android 12 及更高版本：颜色跟随你的壁纸（Material You）。\nWindows、macOS、GNOME 和 KDE：颜色跟随系统强调色。它会在启动时读取，并在窗口每次重新获得焦点时再次读取，因此在系统设置中更改后，回到应用即可生效。\n\n如果无法读取系统颜色（例如在其他 Linux 桌面环境中），则使用下方所选的强调色。"
    override val infoEncryption = "保护流量的加密方式：CCMP（AES）是标准且安全的选择，GCMP 用于 WPA3 和较新的标准，TKIP 已过时。"
    override val infoFreqRange = "网络使用的频谱：中心频率 ± 一半带宽。两个网络的范围重叠时会互相干扰。"
    override val infoHistory = "为时间图和信号统计保存在内存中的扫描次数。覆盖的时长取决于刷新频率：1 秒间隔下 120 次测量为 2 分钟，5 秒间隔下为 10 分钟。"
    override val infoOnChannel = "同一信道上的其他接入点。它们共享空中时间：同一时刻只有一台设备能发送，这会降低所有设备的速度。"
    override val infoOverlap = "相邻信道上的接入点。在 2.4 GHz 下，信道间隔为 5 MHz，但宽度为 20 MHz：相距不到 5 的两个信道会部分重叠（只有 1、6 和 11 完全不重叠）。部分重叠会产生干扰，比共用同一信道更糟。在 5 GHz 和 6 GHz 下，20 MHz 信道不会重叠。"
    override val infoPauseBg = "在电脑上，窗口最小化期间不会进行任何扫描：不会运行系统命令，无线电也不会被打扰。在 Android 上，应用离开屏幕后不会进行扫描。你返回后扫描会立即恢复。\n\n关闭此选项可在窗口最小化时继续记录。不过 Android 本身会严格限制后台扫描，因此你只能得到很少的结果。"
    override val infoQuality = "仅根据 RSSI 评定：从 −55 dBm 起为极佳，−66 起为良好，−77 起为一般，−88 起为较弱，低于此为很弱。实际质量还取决于噪声和干扰，而大多数网卡不会提供这些数据。"
    override val infoRefresh = "每次刷新时，应用都会向 Wi-Fi 网卡请求附近网络的列表。“即时”会在上一次扫描结束后立即开始新的扫描（每秒最多 4 次）：真正的限制来自系统，而不是应用。\n\nAndroid：前台应用大约每 2 分钟可发起 4 次扫描。更快的请求会被忽略，应用只会收到系统已知的结果。在 Android 10 及更高版本中，开发者选项 › Wi-Fi 扫描限制 可解除此限制。\n\nWindows：系统只会定期更新网络列表（通常每隔几秒），因此刷新得更快基本只会返回相同的数据。\n\nLinux（NetworkManager）：每次刷新都会强制进行一次新的无线电扫描，可能会短暂干扰连接。\n\n高频率会持续占用处理器和 Wi-Fi 无线电。长时间使用时，建议设置为 5 秒或更长。"
    override val infoSecurity = "接入点声明的保护方式。WPA3（SAE）最安全，使用 AES 的 WPA2 仍然可以接受，WPA 和 WEP 已被攻破，“开放”表示没有加密。网卡提供的原始能力字符串显示在名称下方。"
    override val infoStandard = "IEEE 802.11 世代：802.11n 对应 Wi-Fi 4，ac 对应 Wi-Fi 5，ax 对应 Wi-Fi 6 / 6E，be 对应 Wi-Fi 7。较新的世代更快，在拥挤环境中表现更好，但你的设备也必须支持。"
    override val infoStd = "已记录历史中信号的标准差。较低的值（低于 3 dB）表示链路稳定；较高的值说明存在移动、干扰或信号处于临界状态。"
    override val infoStrength = "RSSI（Received Signal Strength Indicator）以 dBm 表示，是始终为负的对数功率刻度：越接近 0，信号越强。每损失 3 dB，接收功率减半。\n\n百分比等于 2 × (dBm + 100)，限制在 0–100 %。这是一种简单的近似：每个厂商使用各自的刻度。\n\n在 Windows 上，系统只提供质量百分比，Signalio 用 质量 / 2 − 100 将其换算为 dBm。该值为近似值。"
    override val infoVendor = "由 BSSID 的前 3 个字节（OUI）推断，这些字节由 IEEE 分配给芯片和设备制造商。它指的是无线电模块的制造商，不一定是设备外壳上的品牌。私有（随机）地址没有制造商。"
    override val infoWidth = "信道宽度：20、40、80 或 160 MHz。信道越宽速度越快，但占用的频谱越多：重叠更多，抗干扰能力更差。在 2.4 GHz 下，20 MHz 通常是最佳选择。"
    override val infoWps = "WPS（Wi-Fi Protected Setup）允许通过按钮或 PIN 码配对设备。PIN 方式存在已知漏洞：建议在路由器上关闭 WPS。"
    override val insightsTitle = "诊断"
    override val ipAddress = "IP 地址"
    override val jitter = "抖动"
    override val language = "语言"
    override val languageDesc = "应用语言"
    override val lastSeen = "最后检测到"
    override val license = "许可证"
    override val licenseDesc = "GPL-3.0 或更高版本。基于 WiFiAnalyzer 和 Metrolist。"
    override val licenseNoteMetrolist = "源自 Metrolist 的文件采用 GPL-3.0：因此 Signalio 整体以 GPL-3.0 发布。"
    override val licensesDesc = "Signalio 使用的项目、库、字体和数据"
    override val licensesIntro = "Signalio 是自由软件。它基于下列开源作品；每个项目保留各自的许可证。"
    override val licensesTitle = "开源许可证"
    override val linkSpeed = "链路速率"
    override val liveSpeed = "实时速度"
    override val macInfoBody = "自 Android 10 起，系统对应用隐藏了硬件 MAC 地址，且没有任何权限可以解除。Android 还会为每个 Wi-Fi 网络使用不同的私有 MAC 地址。你可以在 设置 › Wi-Fi › 你的网络 › 高级 › 隐私 / MAC 地址类型 中查看某个网络的地址。"
    override val macInfoTitle = "为什么 MAC 地址被隐藏？"
    override val macUnavailable = "MAC 地址被 Android 隐藏"
    override val mapOff = "无地图"
    override val mapPlan = "平面"
    override val mapSatellite = "卫星"
    override val mapWaitingFix = "获得 GPS 位置后将显示地图。"
    override val markHere = "在此标记"
    override val measuringLatency = "正在测量延迟..."
    override val nameUnavailable = "名称不可用（需要位置权限）"
    override val netCountLabel = "个网络"
    override val networkAdapters = "网络适配器"
    override val networkName = "网络"
    override val networksNearby = "个附近网络"
    override val no = "否"
    override val noChannelsAllowed = "没有允许使用的信道"
    override val noEthernet = "未检测到以太网适配器"
    override val noMatch = "没有网络符合此筛选条件。"
    override val noNetworksBand = "此频段没有网络"
    override val noSearchResult = "没有与搜索匹配的网络"
    override val notConnected = "未连接 Wi-Fi"
    override val notConnectedHint = "连接到网络后，详情会显示在这里。"
    override val onThisChannel = "此信道上的网络"
    override val openSourceLibs = "库"
    override val overlapping = "重叠的网络"
    override val paletteStyle = "调色板风格"
    override val paletteStyleDesc = "根据强调色生成颜色的方式"
    override val pause = "暂停"
    override val pauseBackground = "不可见时暂停"
    override val pauseBackgroundDesc = "应用最小化或在后台时停止扫描"
    override val peakSpeed = "峰值"
    override val ping = "Ping"
    override val pingAvg = "Ping - 平均"
    override val pingMax = "Ping - 最大"
    override val pingMin = "Ping - 最小"
    override val previewBody = "你的颜色、形状和字体"
    override val previewTitle = "预览"
    override val protocol = "协议"
    override val publicIp = "你的公网 IP"
    override val pureBlack = "纯黑"
    override val pureBlackDesc = "深色模式下使用深邃的黑色背景"
    override val qExcellent = "极佳"
    override val qFair = "一般"
    override val qGood = "良好"
    override val qVeryWeak = "很弱"
    override val qWeak = "较弱"
    override val quality = "质量"
    override val ratingExcellent = "极佳"
    override val ratingFair = "一般"
    override val ratingGood = "良好"
    override val ratingPoor = "较差"
    override val ready = "就绪"
    override val recommended = "推荐"
    override val record = "记录"
    override val reduceMotion = "减少动画"
    override val reduceMotionDesc = "更柔和、更短的动画"
    override val refreshHeavy = "快速刷新会消耗更多电量和处理器资源"
    override val refreshInstant = "即时"
    override val reportTitle = "Wi-Fi 报告"
    override val resetAction = "重置"
    override val resetBody = "所有设置都将恢复为默认值。"
    override val resetSettings = "重置设置"
    override val resetSettingsDesc = "恢复所有默认值"
    override val resetTitle = "重置设置？"
    override val resultTitle = "结果"
    override val save = "保存"
    override val saveCsv = "保存为 CSV"
    override val saveFile = "保存到文件"
    override val saveJson = "保存为 JSON"
    override val savePdf = "保存 PDF 报告"
    override val saveSpeedHistory = "保存测试历史"
    override val saveSpeedHistoryDesc = "在“速度”标签页中保留最近的结果"
    override val scanInterval = "刷新频率"
    override val scanIntervalDesc = "重新扫描附近网络的频率"
    override val searchNetworks = "搜索网络"
    override val secAbout = "关于"
    override val secAccessPoints = "接入点"
    override val secAppearance = "外观"
    override val secBands = "使用的频段"
    override val secChannel = "信道"
    override val secColors = "颜色"
    override val secData = "数据"
    override val secDevice = "我的设备"
    override val secLook = "样式和动画"
    override val secNetwork = "网络"
    override val secScanning = "扫描"
    override val secSecurityDetails = "安全详情"
    override val secSignal = "信号"
    override val secSpeed = "速度测试"
    override val secSpeedDetails = "详情"
    override val secUnits = "单位"
    override val security = "安全性"
    override val selectNetwork = "选择一个网络以查看详情"
    override val server = "服务器"
    override val serverHost = "服务器主机"
    override val serverLocation = "服务器位置"
    override val sessionClear = "清除会话"
    override val sessionExport = "导出会话"
    override val sessionRecord = "记录会话"
    override val sessionScans = "次扫描"
    override val sessionStop = "停止记录"
    override val shareCsv = "以 CSV 分享"
    override val shareJson = "以 JSON 分享"
    override val shareText = "以文本分享"
    override val showHidden = "显示隐藏网络"
    override val showHiddenDesc = "不广播名称的网络"
    override val showLess = "收起"
    override val showVendor = "显示制造商"
    override val showVendorDesc = "在网络卡片上显示制造商标签"
    override val signalHistory = "信号历史"
    override val signalUnit = "信号强度"
    override val sortBandAsc = "频段"
    override val sortBy = "排序方式"
    override val sortChannelAsc = "信道"
    override val sortNameAsc = "名称 (A 到 Z)"
    override val sortSignalAsc = "信号最弱优先"
    override val sortSignalDesc = "信号最强优先"
    override val speedUnit = "速度"
    override val startTest = "开始测试"
    override val statAvg = "平均值"
    override val statMax = "最大值"
    override val statMin = "最小值"
    override val statSeen = "扫描中出现率"
    override val statStd = "标准差"
    override val statsTitle = "信号统计"
    override val stopTest = "停止"
    override val strength = "强度"
    override val tagline = "现代 Wi-Fi 分析工具"
    override val tapToSetUrl = "点击输入地址"
    override val testDuration = "测试时长"
    override val testDurationDesc = "每个阶段（下载、上传）"
    override val testFailed = "测试失败"
    override val testServer = "测试服务器"
    override val testServerDesc = "测量速度的位置"
    override val theme = "主题"
    override val themeDesc = "浅色、深色或跟随系统"
    override val thisAp = "此接入点"
    override val totalTime = "总时长"
    override val tryAnotherServer = "请在设置中尝试其他服务器。"
    override val undo = "撤销"
    override val unknown = "未知"
    override val upload = "上传"
    override val uploadUnsupported = "此服务器不支持上传测试。"
    override val uploadUrlLabel = "上传地址（可选）"
    override val usage4k = "4K 流媒体"
    override val usageBrowse = "网页浏览"
    override val usageCalls = "视频通话"
    override val usageGaming = "在线游戏"
    override val usageHd = "高清视频"
    override val usageTitle = "你的网络可以支持"
    override val vendor = "制造商"
    override val viewAllHistory = "显示全部"
    override val viewAvailable = "国家"
    override val viewGraph = "图表"
    override val viewRating = "评分"
    override val viewTable = "表格"
    override val viewTime = "时间"
    override val warning = "注意"
    override val width = "宽度"
    override val wifiStandard = "Wi-Fi 标准"
    override val wps = "WPS"
    override val yes = "是"

    override fun strongest(
        ssid: String,
        signal: String,
    ) = "最强：$ssid ($signal)"

    override fun txRx(
        tx: Int,
        rx: Int,
    ) = "发送 $tx / 接收 $rx Mb/s"

    override fun selectedInfo(
        ssid: String,
        dbm: Int,
        ch: Int,
        width: Int,
    ) = "$ssid - $dbm dBm - 信道 $ch - $width MHz"

    override fun channelN(ch: Int) = "信道 $ch"

    override fun apCount(n: Int) = "$n 个接入点"

    override fun hmReady(acc: Int) = "GPS 精度：+/- $acc 米。点击“记录”并走动，或点击添加测量点。"

    override fun uploadFailed(reason: String) = "上传失败：$reason"

    override fun samples(n: Int) = "$n 次测量"

    override fun seconds(n: Int) = "$n 秒"

    override fun importDoneBody(n: Int) = "已恢复 $n 个值。"

    override fun bestChannel(
        ch: Int,
        aps: Int,
        score: Float,
    ) = "最佳信道：$ch（$aps 个接入点，评分 ${score.r1()}）"

    override fun measurements(n: Int) = if (n <= 1) "次测量" else "次测量"

    override fun savedCount(n: Int) = if (n <= 1) "已保存 $n 个" else "已保存 $n 个"

    override fun refreshValue(sec: Int) =
        when {
            sec <= 0 -> "即时"
            sec < 60 -> "$sec 秒"
            sec % 60 == 0 -> "${sec / 60} 分钟"
            else -> "${sec / 60} 分 ${sec % 60} 秒"
        }

    override fun dataSize(bytes: Long) =
        if (bytes >=
            1_000_000_000L
        ) {
            "${(bytes / 1e8).toFloat().div(10f).r1().replace('.', '.')} GB"
        } else {
            "${(bytes / 1e6).toFloat().r1().replace('.', '.')} MB"
        }

    override fun insightTitle(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "开放网络：${i.a}"
            InsightKind.WEAK_SECURITY -> "安全性较弱：${i.a}"
            InsightKind.WEAK_CONNECTION -> "连接较弱"
            InsightKind.CROWDED -> "信道拥挤"
            InsightKind.OVERLAP -> "信道重叠"
            InsightKind.HIDDEN -> "隐藏网络"
            InsightKind.MULTIBAND -> "多频段网络"
        }

    override fun insightDetail(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "没有加密：其他人可能读取流量。"
            InsightKind.WEAK_SECURITY -> "使用 ${i.b}。建议使用 WPA2 或 WPA3。"
            InsightKind.WEAK_CONNECTION -> "你的信号为 ${i.n} dBm。请靠近路由器。"
            InsightKind.CROWDED -> "另有 ${i.n} 个网络使用 ${i.a} 号信道。请查看“信道”标签页。"
            InsightKind.OVERLAP -> "${i.a} 号信道与相邻信道重叠。1、6 和 11 号信道不会重叠。"
            InsightKind.HIDDEN -> "${i.n} 个网络不广播名称。"
            InsightKind.MULTIBAND -> "${i.n} 个网络在多个频段上可用。"
        }

    override fun tab(t: Tab) =
        when (t) {
            Tab.Networks -> "网络"
            Tab.Channels -> "信道"
            Tab.Heatmap -> "地图"
            Tab.Speed -> "速度"
            Tab.Settings -> "设置"
            else -> EnStrings.tab(t)
        }

    override fun deviceSection(k: DeviceSectionKind) =
        when (k) {
            DeviceSectionKind.SYSTEM -> "系统"
            DeviceSectionKind.PROCESSOR -> "处理器"
            DeviceSectionKind.GRAPHICS -> "图形"
            DeviceSectionKind.MEMORY -> "内存"
            DeviceSectionKind.STORAGE -> "存储"
            DeviceSectionKind.DISPLAY -> "显示屏"
            DeviceSectionKind.BATTERY -> "电池"
            DeviceSectionKind.NETWORK -> "Wi-Fi 功能"
            else -> EnStrings.deviceSection(k)
        }

    override fun deviceField(f: DeviceField) =
        when (f) {
            DeviceField.DEVICE -> "设备"
            DeviceField.MANUFACTURER -> "制造商"
            DeviceField.MODEL -> "型号"
            DeviceField.OS -> "操作系统"
            DeviceField.OS_VERSION -> "版本"
            DeviceField.ARCHITECTURE -> "架构"
            DeviceField.KERNEL -> "内核"
            DeviceField.HOSTNAME -> "计算机名称"
            DeviceField.SECURITY_PATCH -> "安全补丁"
            DeviceField.BOARD -> "主板"
            DeviceField.BIOS -> "BIOS / 固件"
            DeviceField.CPU -> "处理器"
            DeviceField.CORES -> "核心数"
            DeviceField.THREADS -> "线程数"
            DeviceField.MAX_FREQ -> "最高频率"
            DeviceField.SOC -> "芯片"
            DeviceField.GPU -> "显卡"
            DeviceField.DRIVER -> "驱动程序"
            DeviceField.RAM_TOTAL -> "内存总量"
            DeviceField.RAM_FREE -> "可用内存"
            DeviceField.RESOLUTION -> "分辨率"
            DeviceField.REFRESH_RATE -> "刷新率"
            DeviceField.DENSITY -> "像素密度"
            DeviceField.BATTERY_LEVEL -> "电量"
            DeviceField.BATTERY_STATE -> "状态"
            DeviceField.BATTERY_TEMP -> "温度"
            DeviceField.BATTERY_TECH -> "技术"
            DeviceField.WIFI_STANDARDS -> "支持的标准"
            DeviceField.WIFI_BANDS -> "支持的频段"
            DeviceField.WIFI_CURRENT -> "当前连接"
            DeviceField.WIFI_LINK -> "链路速率"
            DeviceField.WIFI_FEATURES -> "Wi-Fi 功能"
            DeviceField.CELLULAR -> "蜂窝网络 (4G/5G)"
            else -> EnStrings.deviceField(f)
        }

    override fun adapterType(a: AdapterType) =
        when (a) {
            AdapterType.ETHERNET -> "以太网"
            AdapterType.WIFI -> "Wi-Fi"
            AdapterType.CELLULAR -> "蜂窝网络"
            AdapterType.BLUETOOTH -> "蓝牙"
            AdapterType.OTHER -> "其他"
            else -> EnStrings.adapterType(a)
        }

    override fun themeModeLabel(m: ThemeMode) =
        when (m) {
            ThemeMode.SYSTEM -> "跟随系统"
            ThemeMode.LIGHT -> "浅色"
            ThemeMode.DARK -> "深色"
            else -> EnStrings.themeModeLabel(m)
        }

    override fun paletteLabel(p: ThemePaletteStyle) =
        when (p) {
            ThemePaletteStyle.TONAL_SPOT -> "色调点缀"
            ThemePaletteStyle.VIBRANT -> "鲜艳"
            ThemePaletteStyle.EXPRESSIVE -> "表现力"
            ThemePaletteStyle.RAINBOW -> "彩虹"
            ThemePaletteStyle.FRUIT_SALAD -> "水果沙拉"
            ThemePaletteStyle.MONOCHROME -> "单色"
            ThemePaletteStyle.NEUTRAL -> "中性"
            ThemePaletteStyle.CONTENT -> "内容"
            else -> EnStrings.paletteLabel(p)
        }

    override fun signalUnitLabel(u: SignalUnit) =
        when (u) {
            SignalUnit.DBM -> "dBm"
            SignalUnit.PERCENT -> "百分比"
            else -> EnStrings.signalUnitLabel(u)
        }

    override fun distanceUnitLabel(u: DistanceUnit) =
        when (u) {
            DistanceUnit.METERS -> "米"
            DistanceUnit.FEET -> "英尺"
            else -> EnStrings.distanceUnitLabel(u)
        }

    override fun speedUnitLabel(u: SpeedUnit) =
        when (u) {
            SpeedUnit.MBPS -> "兆比特每秒 (Mb/s)"
            SpeedUnit.MBYTES -> "兆字节每秒 (MB/s)"
            else -> EnStrings.speedUnitLabel(u)
        }

    override fun fontLabel(f: FontOption) = if (f == FontOption.SYSTEM) "系统字体" else f.label

    override fun deviceValue(v: String) =
        when (v) {
            "Charging" -> "充电中"
            "Discharging" -> "使用电池"
            "Full" -> "已充满"
            "Not charging" -> "未在充电"
            "Supported" -> "支持"
            "Not supported" -> "不支持"
            else -> v
        }

    override fun country(s: String) =
        when (s) {
            "Global network" -> "全球网络"
            "Germany" -> "德国"
            "Sweden" -> "瑞典"
            "Your own URL" -> "你自己的地址"
            else -> s
        }

    override fun countryName(c: Country) = localizedCountryName(c, "zh")

    override fun languageLabel(l: AppLanguage) =
        when (l) {
            AppLanguage.SYSTEM -> "跟随系统"
            else -> l.nativeName()
        }
}
