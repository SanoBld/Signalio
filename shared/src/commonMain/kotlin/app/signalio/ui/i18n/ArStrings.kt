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

/** Arabic strings. Any member not overridden here falls back to English. */
object ArStrings : Strings by EnStrings {
    override val accentColor = "لون التمييز"
    override val accentDesc = "يُستخدم إذا كانت ألوان النظام معطّلة أو غير متاحة"
    override val adapterConnected = "متصل"
    override val adapterDisconnected = "غير متصل"
    override val alertBelow = "الاتصال أقل من حد التنبيه الخاص بك"
    override val alertThreshold = "حد التنبيه"
    override val alertsDesc = "التنبيه عندما ينخفض الاتصال عن حد معيّن"
    override val alertsTitle = "تنبيه الإشارة"
    override val all = "الكل"
    override val apsSameName = "نقاط الوصول بهذا الاسم"
    override val authentication = "المصادقة"
    override val avgSpeed = "المتوسط"
    override val back = "رجوع"
    override val backupDesc = ""
    override val backupTitle = "النسخ الاحتياطي"
    override val band = "النطاق"
    override val bandsUsed = "النطاقات المستخدمة"
    override val bestAlternative = "بديل"
    override val bssid = "BSSID"
    override val cancel = "إلغاء"
    override val catAboutDesc = "الإصدار، التراخيص، الشكر، إعادة الضبط"
    override val catAppearanceDesc = "السمة، الألوان، الخط، اللغة، الحركات"
    override val catDataDesc = "المفضلة والبيانات المحفوظة"
    override val catDeviceDesc = "مكوّنات هذا الجهاز ونظامه ومحوّلات الشبكة فيه"
    override val catScanningDesc = "معدل التحديث، السجل، النطاق الافتراضي"
    override val catSpeedDesc = "الخادم، المدة، السجل"
    override val catUnitsDesc = "وحدات الإشارة والمسافة والسرعة"
    override val centerFreq = "التردد المركزي"
    override val change = "تغيير"
    override val channel = "القناة"
    override val channelShort = "قناة"
    override val clearAction = "مسح"
    override val clearFavBody = "ستُحذف كل الشبكات المفضلة."
    override val clearFavTitle = "مسح المفضلة؟"
    override val clearHistory = "مسح السجل"
    override val clearSpeedBody = "ستُحذف كل نتائج اختبارات السرعة."
    override val clearSpeedHistory = "سجل اختبارات السرعة"
    override val clearSpeedHistoryDesc = "حذف كل النتائج المحفوظة"
    override val clearSpeedTitle = "مسح السجل؟"
    override val close = "إغلاق"
    override val compactCards = "بطاقات شبكة مضغوطة"
    override val compactCardsDesc = "يخفي شريط الإشارة والتسميات في بطاقات الشبكات"
    override val connectedPill = "متصل"
    override val connectionAtTest = "الاتصال أثناء الاختبار"
    override val connectionTitle = "الاتصال"
    override val copied = "تم النسخ"
    override val countryDesc = "يحدد قنوات Wi-Fi المسموح بها في موقعك"
    override val countryNote = "بيانات إرشادية من WiFiAnalyzer. تتغير اللوائح: تحقق من الجهة المحلية المختصة."
    override val countryTitle = "البلد / المنطقة"
    override val credits = "الشكر والتقدير"
    override val creditsDesc = "أفكار الخريطة الحرارية: wifi-heatmapper وWaveScope (MIT). الخطوط: Inter وMaple Mono (OFL)."
    override val customServer = "خادم مخصص"
    override val dataAttribution = "بيانات الخريطة وصورها"
    override val dataUsed = "البيانات المستهلكة"
    override val dateLabel = "التاريخ"
    override val defaultBand = "النطاق الافتراضي"
    override val defaultBandDesc = "يستخدمه المخطط وتقييم القنوات"
    override val defaultMap = "خلفية الخريطة الحرارية"
    override val defaultMapDesc = "الخريطة المعروضة خلف الخريطة الحرارية"
    override val deleteEntry = "حذف هذا الاختبار"
    override val deviceLoading = "جارٍ قراءة العتاد…"
    override val deviceRefresh = "تحديث"
    override val deviceShare = "نسخ أو مشاركة"
    override val deviceUnavailable = "معلومات العتاد غير متاحة على هذا الجهاز."
    override val distanceDesc = "المسافة التقديرية إلى نقاط الوصول"
    override val distanceUnit = "المسافة"
    override val dns = "DNS"
    override val done = "اكتمل"
    override val download = "التنزيل"
    override val downloadUrlLabel = "عنوان التنزيل (ملف كبير)"
    override val dynamicColor = "ألوان النظام"
    override val dynamicColorDesc = "ألوان خلفية الشاشة (أندرويد) أو لون التمييز في النظام (ويندوز، macOS، لينكس)"
    override val encryption = "التشفير"
    override val estDistance = "المسافة التقديرية"
    override val exportBackup = "تصدير الإعدادات"
    override val exportBackupDesc = "حفظ الإعدادات والمفضلة في ملف"
    override val exportHistory = "تصدير السجل"
    override val exportMenu = "المشاركة والتصدير"
    override val exportPoints = "تصدير القياسات (CSV)"
    override val favoriteNetworks = "الشبكات المفضلة"
    override val favorites = "المفضلة"
    override val filterSecurity = "الأمان"
    override val filterStrength = "أدنى إشارة"
    override val font = "الخط"
    override val fontDesc = "الخط المستخدم في التطبيق كله"
    override val freqRange = "نطاق الترددات"
    override val frequency = "التردد"
    override val gateway = "البوابة"
    override val hiddenNetwork = "(شبكة مخفية)"
    override val hintTapCurve = "المس منحنى أو اسمًا لإبراز شبكة"
    override val historyEmpty = "ستظهر نتائجك هنا."
    override val historyLength = "طول السجل"
    override val historyLengthDesc = "القياسات المحفوظة للرسم الزمني"
    override val historyTitle = "السجل"
    override val hmAps = "نقاط الوصول"
    override val hmBestAp = "أفضل نقطة وصول"
    override val hmChangePlan = "تغيير المخطط"
    override val hmExportCsvAll = "تصدير القياسات (CSV، كل نقاط الوصول)"
    override val hmExportProject = "حفظ المشروع (JSON)"
    override val hmExportSvg = "تصدير الخريطة (SVG)"
    override val hmGpsOff = "الموقع معطّل أو مرفوض. المس المخطط لوضع القياسات يدويًا."
    override val hmHint = "اقرص أو مرّر للتكبير، واسحب للتحريك."
    override val hmMetricAvg = "المتوسط"
    override val hmMetricCov = "مغطّى"
    override val hmMetricMax = "الأقوى"
    override val hmMetricMin = "الأضعف"
    override val hmNoGps = "المس المخطط لوضع القياسات (لا يوجد GPS على هذا الجهاز)."
    override val hmNoReadings = "لم تُكتشف أي نقطة وصول بعد."
    override val hmOpacity = "العتامة"
    override val hmOpenProject = "فتح مشروع"
    override val hmPlan = "مخطط الطابق"
    override val hmPlanInvalid = "تعذّرت قراءة هذه الصورة."
    override val hmPlanWidth = "عرض المخطط"
    override val hmPlanWidthDesc = "العرض الحقيقي للمخطط بالأمتار، للحصول على مسافات ومقياس دقيقين."
    override val hmProjectInvalid = "هذا الملف ليس مشروع خريطة حرارية صالحًا لـ Signalio."
    override val hmRemovePlan = "إزالة المخطط"
    override val hmShareSummary = "مشاركة الملخص"
    override val hmTapToMeasure = "المس المخطط في المكان الذي تقف فيه للقياس. اضغط مطولًا على نقطة لحذفها."
    override val hmThreshold = "حد التغطية"
    override val hmViewCoverage = "التغطية"
    override val hmViewSignal = "الإشارة"
    override val hmWaiting = "في انتظار GPS. يعمل بشكل أفضل في الهواء الطلق أو في المساحات الواسعة المفتوحة."
    override val hmZoomReset = "إعادة تمركز العرض"
    override val importBackup = "استيراد الإعدادات"
    override val importBackupDesc = "الاستعادة من نسخة Signalio احتياطية"
    override val importDoneTitle = "تمت استعادة الإعدادات"
    override val importFailBody = "هذا الملف ليس نسخة Signalio احتياطية صالحة."
    override val importFailTitle = "فشل الاستيراد"
    override val includeHistory = "تضمين سجل الاختبارات"
    override val includeHistoryDesc = "إضافة اختبارات السرعة السابقة إلى النسخة الاحتياطية"
    override val infoAlertThreshold = "تُقارَن بقيمة RSSI (قوة الإشارة المستلمة) للشبكة المتصل بها، بوحدة dBm. نحو −50 dBm ممتاز؛ و−67 dBm هو الحد الأدنى المعتاد لمكالمات الفيديو والبث؛ وتحت −80 dBm يصبح الاتصال غير موثوق."
    override val infoAuth = "الطريقة التي تثبت بها الأجهزة هويتها: PSK كلمة مرور مشتركة، وSAE تبادل كلمة المرور في WPA3 (محمي من التخمين دون اتصال)، وEAP / 802.1X يستخدم حسابات فردية (شبكات الشركات)."
    override val infoCenterFreq = "منتصف نطاق الترددات الذي تستخدمه الشبكة. مع قنوات بعرض 40 MHz أو أكثر، يختلف عن تردد القناة الرئيسية."
    override val infoChannel = "القناة شريحة مرقّمة من النطاق ذات تردد ثابت: القناة 6 عند 2437 MHz والقناة 36 عند 5180 MHz. ينبغي للشبكات المتجاورة أن تستخدم قنوات مختلفة."
    override val infoCountry = "يحدد النطاق التنظيمي القنوات وقدرات الإرسال القصوى المسموح بها. يستخدمه Signalio فقط لتصفية القنوات التي يقترحها؛ ولا يغيّر أي إعداد في بطاقة Wi-Fi أو الراوتر لديك. البيانات إرشادية: تحقق من قواعد الجهة التنظيمية المحلية."
    override val infoDefaultBand = "النطاق الذي يظهر أولًا في مخطط القنوات والتقييم.\n2.4 GHz: أطول مدى لكنه مزدحم جدًا.\n5 GHz: أسرع بمدى أقصر.\n6 GHz: Wi-Fi 6E / 7، الأقل ازدحامًا، ويتطلب عتادًا متوافقًا."
    override val infoDistance = "تقدير يعتمد على الإشارة والتردد وفق نموذج فقد المسار في الفضاء الحر. تغيّر الجدران والأثاث واتجاه الهوائي النتيجة كثيرًا: اعتبرها رتبة قدر لا قياسًا."
    override val infoDynamicColor = "أندرويد 12 وما بعده: تتبع الألوان خلفية الشاشة (Material You).\nويندوز وmacOS وGNOME وKDE: تتبع الألوان لون التمييز في النظام. يُقرأ عند التشغيل وفي كل مرة تستعيد فيها النافذة التركيز، لذلك يُطبَّق أي تغيير في إعدادات النظام عند عودتك إلى التطبيق.\n\nإذا تعذّرت قراءة لون النظام (مثلًا على سطح مكتب لينكس آخر)، يُستخدم لون التمييز المختار أدناه."
    override val infoEncryption = "التشفير الذي يحمي حركة البيانات: CCMP (‏AES) هو الخيار القياسي الآمن، وGCMP تستخدمه WPA3 والمعايير الحديثة، وTKIP قديم."
    override val infoFreqRange = "الطيف الذي تستخدمه الشبكة: التردد المركزي ± نصف العرض. تتداخل شبكتان عندما تتقاطع نطاقاتهما."
    override val infoHistory = "عدد عمليات الفحص المحفوظة في الذاكرة للرسم الزمني وإحصاءات الإشارة. تعتمد المدة المغطاة على معدل التحديث: 120 قياسًا بفاصل ثانية واحدة تساوي دقيقتين، وبفاصل 5 ثوانٍ تساوي 10 دقائق."
    override val infoOnChannel = "نقاط وصول أخرى على القناة نفسها. تتقاسم زمن البث: جهاز واحد فقط يمكنه الإرسال في كل لحظة، مما يخفض سرعة الجميع."
    override val infoOverlap = "نقاط وصول على قنوات متقاربة. في 2.4 GHz تفصل بين القنوات 5 MHz لكن عرض كل منها 20 MHz: القناتان اللتان يقل البُعد بينهما عن 5 تتداخلان جزئيًا (القنوات 1 و6 و11 وحدها منفصلة تمامًا). التداخل الجزئي يسبب تشويشًا أسوأ من مشاركة القناة نفسها. في 5 و6 GHz لا تتداخل القنوات بعرض 20 MHz."
    override val infoPauseBg = "على الحاسوب لا يُفحص شيء أثناء تصغير النافذة: لا يُشغَّل أي أمر في النظام ويُترك الراديو في حاله. على أندرويد لا يُفحص شيء عندما يغادر التطبيق الشاشة. يستأنف الفحص فور عودتك.\n\nعطّل هذا الخيار لمواصلة التسجيل والنافذة مصغّرة. يقيّد أندرويد عمليات الفحص في الخلفية بشدة على أي حال: ستحصل على نتائج قليلة جدًا."
    override val infoQuality = "تقييم يعتمد على RSSI وحده: ممتازة من −55 dBm، جيدة من −66، متوسطة من −77، ضعيفة من −88، وضعيفة جدًا دون ذلك. تعتمد الجودة الفعلية أيضًا على الضوضاء والتداخل، وهو ما لا تبلّغ عنه معظم البطاقات."
    override val infoRefresh = "عند كل تحديث يطلب التطبيق من محوّل Wi-Fi قائمة الشبكات القريبة. يبدأ الخيار «فوري» فحصًا جديدًا فور انتهاء الفحص السابق (4 مرات في الثانية كحد أقصى): الحد الحقيقي يفرضه النظام وليس التطبيق.\n\nأندرويد: يستطيع تطبيق في المقدمة إجراء نحو 4 عمليات فحص كل دقيقتين. تُتجاهل الطلبات الأسرع ولا يتلقى التطبيق إلا النتائج التي يعرفها النظام بالفعل. في أندرويد 10 وما بعده، يرفع خيار خيارات المطوّر › تقييد فحص Wi-Fi هذا القيد.\n\nويندوز: يحدّث النظام قائمة الشبكات بشكل دوري فقط (عادةً كل بضع ثوانٍ)، لذلك يعيد التحديث الأسرع البيانات نفسها في الغالب.\n\nلينكس (NetworkManager): كل تحديث يفرض فحصًا راديويًا جديدًا، وقد يعطّل الاتصال لوهلة قصيرة.\n\nالتردد العالي يشغل المعالج وراديو Wi-Fi باستمرار. في الجلسات الطويلة، تُعد 5 ثوانٍ أو أكثر حلًا وسطًا جيدًا."
    override val infoSecurity = "الحماية التي تعلن عنها نقطة الوصول. WPA3 (‏SAE) هي الأكثر أمانًا، وWPA2 مع AES ما تزال مقبولة، وWPA وWEP مخترقتان، و«مفتوحة» تعني بلا تشفير. تظهر سلسلة القدرات الخام التي توفرها البطاقة تحت الاسم."
    override val infoStandard = "جيل IEEE 802.11: يقابل 802.11n الجيل Wi-Fi 4، وac الجيل Wi-Fi 5، وax الجيل Wi-Fi 6 / 6E، وbe الجيل Wi-Fi 7. الأجيال الحديثة أسرع وتتعامل بشكل أفضل مع الأماكن المزدحمة، لكن يجب أن يدعمها جهازك أيضًا."
    override val infoStd = "الانحراف المعياري للإشارة في السجل المسجَّل. القيمة المنخفضة (أقل من 3 dB) تدل على وصلة مستقرة؛ والقيمة العالية تكشف حركة أو تداخلًا أو إشارة على الحافة."
    override val infoStrength = "RSSI (Received Signal Strength Indicator) بوحدة dBm: مقياس لوغاريتمي للقدرة يكون دائمًا سالبًا؛ كلما اقترب من 0 كانت الإشارة أقوى. كل خسارة بمقدار 3 dB تخفض القدرة المستلمة إلى النصف.\n\nالنسبة المئوية = 2 × (dBm + 100) ضمن المدى 0–100 %. وهو تقريب بسيط: لكل مصنّع مقياسه الخاص.\n\nفي ويندوز يعطي النظام نسبة جودة فقط، يحوّلها Signalio إلى dBm بالمعادلة الجودة / 2 − 100. هذه القيمة تقريبية."
    override val infoVendor = "مستنتج من أول 3 بايتات من BSSID (‏OUI) التي يخصصها IEEE لمصنّعي الشرائح والأجهزة. يدل على مصنّع الراديو وليس دائمًا على علامة الجهاز. العناوين الخاصة (العشوائية) لا مصنّع لها."
    override val infoWidth = "عرض القناة: 20 أو 40 أو 80 أو 160 MHz. القناة الأعرض أسرع لكنها تشغل طيفًا أكبر: تتداخل أكثر وتتحمل التداخل بشكل أسوأ. في 2.4 GHz يكون 20 MHz عادةً أفضل خيار."
    override val infoWps = "يتيح WPS (Wi-Fi Protected Setup) إقران جهاز بزر أو برمز PIN. لطريقة PIN ثغرات معروفة: يُنصح بتعطيل WPS في الراوتر."
    override val insightsTitle = "التشخيص"
    override val ipAddress = "عنوان IP"
    override val jitter = "الارتعاش"
    override val language = "اللغة"
    override val languageDesc = "لغة التطبيق"
    override val lastSeen = "آخر ظهور"
    override val license = "الرخصة"
    override val licenseDesc = "GPL-3.0 أو أحدث. مبني على WiFiAnalyzer وMetrolist."
    override val licenseNoteMetrolist = "الملفات المشتقة من Metrolist مرخّصة بموجب GPL-3.0: لذلك يُوزَّع Signalio في مجمله بموجب GPL-3.0."
    override val licensesDesc = "المشاريع والمكتبات والخطوط والبيانات التي يستخدمها Signalio"
    override val licensesIntro = "Signalio برنامج حر. يعتمد على أعمال المصدر المفتوح أدناه؛ ويحتفظ كل مشروع برخصته الخاصة."
    override val licensesTitle = "تراخيص المصدر المفتوح"
    override val linkSpeed = "سرعة الوصلة"
    override val liveSpeed = "السرعة المباشرة"
    override val macInfoBody = "منذ أندرويد 10 يخفي النظام عنوان MAC الخاص بالعتاد عن التطبيقات، ولا يوجد أي إذن يتيح إظهاره. كما يستخدم أندرويد عنوان MAC خاصًا مختلفًا لكل شبكة Wi-Fi. يمكنك رؤية عنوان شبكة ما في الإعدادات › Wi-Fi › شبكتك › متقدم › الخصوصية / نوع عنوان MAC."
    override val macInfoTitle = "لماذا عنوان MAC مخفي؟"
    override val macUnavailable = "عنوان MAC مخفي من أندرويد"
    override val mapOff = "بلا خريطة"
    override val mapPlan = "مخطط"
    override val mapSatellite = "قمر صناعي"
    override val mapWaitingFix = "تظهر الخريطة بمجرد توفر موقع GPS."
    override val markHere = "ضع علامة هنا"
    override val measuringLatency = "جارٍ قياس زمن الاستجابة..."
    override val nameUnavailable = "الاسم غير متاح (يلزم إذن الموقع)"
    override val netCountLabel = "شبكات"
    override val networkAdapters = "محوّلات الشبكة"
    override val networkName = "الشبكة"
    override val networksNearby = "شبكات قريبة"
    override val no = "لا"
    override val noChannelsAllowed = "لا توجد قنوات مسموح بها"
    override val noEthernet = "لم يُكتشف أي محوّل Ethernet"
    override val noMatch = "لا توجد شبكة تطابق هذا المرشّح."
    override val noNetworksBand = "لا توجد شبكات في هذا النطاق"
    override val noSearchResult = "لا توجد شبكة تطابق بحثك"
    override val notConnected = "غير متصل بشبكة Wi-Fi"
    override val notConnectedHint = "اتصل بشبكة لعرض تفاصيلها هنا."
    override val onThisChannel = "الشبكات على هذه القناة"
    override val openSourceLibs = "المكتبات"
    override val overlapping = "الشبكات المتداخلة"
    override val paletteStyle = "نمط اللوحة"
    override val paletteStyleDesc = "طريقة توليد الألوان من لون التمييز"
    override val pause = "إيقاف مؤقت"
    override val pauseBackground = "الإيقاف المؤقت عند عدم الظهور"
    override val pauseBackgroundDesc = "يوقف الفحص عندما يكون التطبيق مصغّرًا أو في الخلفية"
    override val peakSpeed = "الذروة"
    override val ping = "Ping"
    override val pingAvg = "Ping - المتوسط"
    override val pingMax = "Ping - الأقصى"
    override val pingMin = "Ping - الأدنى"
    override val previewBody = "ألوانك وأشكالك وخطك"
    override val previewTitle = "معاينة"
    override val protocol = "البروتوكول"
    override val publicIp = "عنوان IP العام الخاص بك"
    override val pureBlack = "أسود خالص"
    override val pureBlackDesc = "خلفية سوداء عميقة في الوضع الداكن"
    override val qExcellent = "ممتازة"
    override val qFair = "متوسطة"
    override val qGood = "جيدة"
    override val qVeryWeak = "ضعيفة جدًا"
    override val qWeak = "ضعيفة"
    override val quality = "الجودة"
    override val ratingExcellent = "ممتاز"
    override val ratingFair = "متوسط"
    override val ratingGood = "جيد"
    override val ratingPoor = "ضعيف"
    override val ready = "جاهز"
    override val recommended = "موصى بها"
    override val record = "تسجيل"
    override val reduceMotion = "تقليل الحركات"
    override val reduceMotionDesc = "حركات أهدأ وأقصر"
    override val refreshHeavy = "التحديث السريع يستهلك مزيدًا من البطارية والمعالج"
    override val refreshInstant = "فوري"
    override val reportTitle = "تقرير Wi-Fi"
    override val resetAction = "إعادة ضبط"
    override val resetBody = "ستعود كل الإعدادات إلى قيمها الافتراضية."
    override val resetSettings = "إعادة ضبط الإعدادات"
    override val resetSettingsDesc = "استعادة كل القيم الافتراضية"
    override val resetTitle = "إعادة ضبط الإعدادات؟"
    override val resultTitle = "النتيجة"
    override val save = "حفظ"
    override val saveCsv = "حفظ بصيغة CSV"
    override val saveFile = "حفظ في ملف"
    override val saveJson = "حفظ بصيغة JSON"
    override val savePdf = "حفظ التقرير بصيغة PDF"
    override val saveSpeedHistory = "حفظ سجل الاختبارات"
    override val saveSpeedHistoryDesc = "يحتفظ بآخر النتائج في تبويب السرعة"
    override val scanInterval = "معدل التحديث"
    override val scanIntervalDesc = "عدد مرات إعادة فحص الشبكات القريبة"
    override val searchNetworks = "البحث عن شبكة"
    override val secAbout = "حول"
    override val secAccessPoints = "نقاط الوصول"
    override val secAppearance = "المظهر"
    override val secBands = "النطاقات المستخدمة"
    override val secChannel = "القناة"
    override val secColors = "الألوان"
    override val secData = "البيانات"
    override val secDevice = "جهازي"
    override val secLook = "النمط والحركات"
    override val secNetwork = "الشبكة"
    override val secScanning = "الفحص"
    override val secSecurityDetails = "تفاصيل الأمان"
    override val secSignal = "الإشارة"
    override val secSpeed = "اختبار السرعة"
    override val secSpeedDetails = "التفاصيل"
    override val secUnits = "الوحدات"
    override val security = "الأمان"
    override val selectNetwork = "اختر شبكة لعرض تفاصيلها"
    override val server = "الخادم"
    override val serverHost = "مضيف الخادم"
    override val serverLocation = "موقع الخادم"
    override val sessionClear = "مسح الجلسة"
    override val sessionExport = "تصدير الجلسة"
    override val sessionRecord = "تسجيل جلسة"
    override val sessionScans = "عمليات فحص"
    override val sessionStop = "إيقاف التسجيل"
    override val shareCsv = "مشاركة بصيغة CSV"
    override val shareJson = "مشاركة بصيغة JSON"
    override val shareText = "مشاركة كنص"
    override val showHidden = "إظهار الشبكات المخفية"
    override val showHiddenDesc = "الشبكات التي لا تبثّ اسمها"
    override val showLess = "عرض أقل"
    override val showVendor = "إظهار المصنّع"
    override val showVendorDesc = "يعرض تسمية المصنّع على بطاقات الشبكات"
    override val signalHistory = "سجل الإشارة"
    override val signalUnit = "قوة الإشارة"
    override val sortBandAsc = "النطاق"
    override val sortBy = "ترتيب حسب"
    override val sortChannelAsc = "القناة"
    override val sortNameAsc = "الاسم (أ إلى ي)"
    override val sortSignalAsc = "الإشارة الأضعف أولًا"
    override val sortSignalDesc = "الإشارة الأقوى أولًا"
    override val speedUnit = "السرعة"
    override val startTest = "بدء الاختبار"
    override val statAvg = "المتوسط"
    override val statMax = "الأقصى"
    override val statMin = "الأدنى"
    override val statSeen = "الحضور في عمليات الفحص"
    override val statStd = "الانحراف المعياري"
    override val statsTitle = "إحصاءات الإشارة"
    override val stopTest = "إيقاف"
    override val strength = "القوة"
    override val tagline = "محلّل Wi-Fi حديث"
    override val tapToSetUrl = "المس لإدخال عنوان"
    override val testDuration = "مدة الاختبار"
    override val testDurationDesc = "لكل مرحلة (التنزيل، الرفع)"
    override val testFailed = "فشل الاختبار"
    override val testServer = "خادم الاختبار"
    override val testServerDesc = "المكان الذي تُقاس فيه السرعة"
    override val theme = "السمة"
    override val themeDesc = "فاتحة أو داكنة أو حسب النظام"
    override val thisAp = "نقطة الوصول هذه"
    override val totalTime = "المدة الإجمالية"
    override val tryAnotherServer = "جرّب خادمًا آخر من الإعدادات."
    override val undo = "تراجع"
    override val unknown = "غير معروف"
    override val upload = "الرفع"
    override val uploadUnsupported = "هذا الخادم لا يسمح باختبار الرفع."
    override val uploadUrlLabel = "عنوان الرفع (اختياري)"
    override val usage4k = "بث 4K"
    override val usageBrowse = "تصفح الويب"
    override val usageCalls = "مكالمات الفيديو"
    override val usageGaming = "الألعاب عبر الإنترنت"
    override val usageHd = "فيديو HD"
    override val usageTitle = "ما يتيحه اتصالك"
    override val vendor = "المصنّع"
    override val viewAllHistory = "عرض الكل"
    override val viewAvailable = "البلدان"
    override val viewGraph = "المخطط"
    override val viewRating = "التقييم"
    override val viewTable = "جدول"
    override val viewTime = "الزمن"
    override val warning = "تنبيه"
    override val width = "العرض"
    override val wifiStandard = "معيار Wi-Fi"
    override val wps = "WPS"
    override val yes = "نعم"

    override fun strongest(
        ssid: String,
        signal: String,
    ) = "الأقوى: $ssid ($signal)"

    override fun txRx(
        tx: Int,
        rx: Int,
    ) = "إرسال $tx / استقبال $rx Mb/s"

    override fun selectedInfo(
        ssid: String,
        dbm: Int,
        ch: Int,
        width: Int,
    ) = "$ssid - $dbm dBm - القناة $ch - $width MHz"

    override fun channelN(ch: Int) = "القناة $ch"

    override fun apCount(n: Int) = "$n نقطة وصول"

    override fun hmReady(acc: Int) = "دقة GPS: +/- $acc م. اضغط تسجيل وامشِ، أو المس لإضافة نقاط."

    override fun uploadFailed(reason: String) = "فشل الرفع: $reason"

    override fun samples(n: Int) = "$n قياسًا"

    override fun seconds(n: Int) = "$n ثانية"

    override fun importDoneBody(n: Int) = "تمت استعادة $n قيمة."

    override fun bestChannel(
        ch: Int,
        aps: Int,
        score: Float,
    ) = "أفضل قناة: $ch ($aps نقطة وصول، التقييم ${score.r1()})"

    override fun measurements(n: Int) = if (n <= 1) "قياس" else "قياسات"

    override fun savedCount(n: Int) = if (n <= 1) "$n محفوظة" else "$n محفوظة"

    override fun refreshValue(sec: Int) =
        when {
            sec <= 0 -> "فوري"
            sec < 60 -> "$sec ث"
            sec % 60 == 0 -> "${sec / 60} د"
            else -> "${sec / 60} د ${sec % 60} ث"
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
            InsightKind.OPEN -> "شبكة مفتوحة: ${i.a}"
            InsightKind.WEAK_SECURITY -> "أمان ضعيف: ${i.a}"
            InsightKind.WEAK_CONNECTION -> "اتصال ضعيف"
            InsightKind.CROWDED -> "قناة مزدحمة"
            InsightKind.OVERLAP -> "قناة متداخلة"
            InsightKind.HIDDEN -> "شبكات مخفية"
            InsightKind.MULTIBAND -> "شبكات متعددة النطاقات"
        }

    override fun insightDetail(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "بلا تشفير: يمكن للآخرين قراءة حركة البيانات."
            InsightKind.WEAK_SECURITY -> "تستخدم ${i.b}. يُنصح بـ WPA2 أو WPA3."
            InsightKind.WEAK_CONNECTION -> "إشارتك ${i.n} dBm. اقترب من الراوتر."
            InsightKind.CROWDED -> "${i.n} شبكات أخرى تستخدم القناة ${i.a}. جرّب تبويب القنوات."
            InsightKind.OVERLAP -> "القناة ${i.a} تتداخل مع القنوات المجاورة. القنوات 1 و6 و11 لا تتداخل."
            InsightKind.HIDDEN -> "${i.n} شبكات لا تبثّ اسمها."
            InsightKind.MULTIBAND -> "${i.n} شبكات متاحة على عدة نطاقات."
        }

    override fun tab(t: Tab) =
        when (t) {
            Tab.Networks -> "الشبكات"
            Tab.Channels -> "القنوات"
            Tab.Heatmap -> "الخريطة"
            Tab.Speed -> "السرعة"
            Tab.Settings -> "الإعدادات"
            else -> EnStrings.tab(t)
        }

    override fun deviceSection(k: DeviceSectionKind) =
        when (k) {
            DeviceSectionKind.SYSTEM -> "النظام"
            DeviceSectionKind.PROCESSOR -> "المعالج"
            DeviceSectionKind.GRAPHICS -> "الرسوميات"
            DeviceSectionKind.MEMORY -> "الذاكرة"
            DeviceSectionKind.STORAGE -> "التخزين"
            DeviceSectionKind.DISPLAY -> "الشاشة"
            DeviceSectionKind.BATTERY -> "البطارية"
            DeviceSectionKind.NETWORK -> "قدرات Wi-Fi"
            else -> EnStrings.deviceSection(k)
        }

    override fun deviceField(f: DeviceField) =
        when (f) {
            DeviceField.DEVICE -> "الجهاز"
            DeviceField.MANUFACTURER -> "المصنّع"
            DeviceField.MODEL -> "الطراز"
            DeviceField.OS -> "نظام التشغيل"
            DeviceField.OS_VERSION -> "الإصدار"
            DeviceField.ARCHITECTURE -> "البنية"
            DeviceField.KERNEL -> "النواة"
            DeviceField.HOSTNAME -> "اسم الحاسوب"
            DeviceField.SECURITY_PATCH -> "تحديث الأمان"
            DeviceField.BOARD -> "اللوحة الأم"
            DeviceField.BIOS -> "BIOS / البرنامج الثابت"
            DeviceField.CPU -> "المعالج"
            DeviceField.CORES -> "الأنوية"
            DeviceField.THREADS -> "الخيوط"
            DeviceField.MAX_FREQ -> "أقصى تردد"
            DeviceField.SOC -> "الشريحة"
            DeviceField.GPU -> "بطاقة الرسوميات"
            DeviceField.DRIVER -> "برنامج التشغيل"
            DeviceField.RAM_TOTAL -> "إجمالي RAM"
            DeviceField.RAM_FREE -> "RAM المتاحة"
            DeviceField.RESOLUTION -> "الدقة"
            DeviceField.REFRESH_RATE -> "معدل التحديث"
            DeviceField.DENSITY -> "الكثافة"
            DeviceField.BATTERY_LEVEL -> "المستوى"
            DeviceField.BATTERY_STATE -> "الحالة"
            DeviceField.BATTERY_TEMP -> "درجة الحرارة"
            DeviceField.BATTERY_TECH -> "التقنية"
            DeviceField.WIFI_STANDARDS -> "المعايير المدعومة"
            DeviceField.WIFI_BANDS -> "النطاقات المدعومة"
            DeviceField.WIFI_CURRENT -> "الاتصال الحالي"
            DeviceField.WIFI_LINK -> "سرعة الوصلة"
            DeviceField.WIFI_FEATURES -> "ميزات Wi-Fi"
            DeviceField.CELLULAR -> "الخلوي (4G/5G)"
            else -> EnStrings.deviceField(f)
        }

    override fun adapterType(a: AdapterType) =
        when (a) {
            AdapterType.ETHERNET -> "Ethernet"
            AdapterType.WIFI -> "Wi-Fi"
            AdapterType.CELLULAR -> "خلوي"
            AdapterType.BLUETOOTH -> "Bluetooth"
            AdapterType.OTHER -> "آخر"
            else -> EnStrings.adapterType(a)
        }

    override fun themeModeLabel(m: ThemeMode) =
        when (m) {
            ThemeMode.SYSTEM -> "حسب النظام"
            ThemeMode.LIGHT -> "فاتحة"
            ThemeMode.DARK -> "داكنة"
            else -> EnStrings.themeModeLabel(m)
        }

    override fun paletteLabel(p: ThemePaletteStyle) =
        when (p) {
            ThemePaletteStyle.TONAL_SPOT -> "نغمة لونية"
            ThemePaletteStyle.VIBRANT -> "نابض"
            ThemePaletteStyle.EXPRESSIVE -> "تعبيري"
            ThemePaletteStyle.RAINBOW -> "قوس قزح"
            ThemePaletteStyle.FRUIT_SALAD -> "سلطة فواكه"
            ThemePaletteStyle.MONOCHROME -> "أحادي اللون"
            ThemePaletteStyle.NEUTRAL -> "محايد"
            ThemePaletteStyle.CONTENT -> "المحتوى"
            else -> EnStrings.paletteLabel(p)
        }

    override fun signalUnitLabel(u: SignalUnit) =
        when (u) {
            SignalUnit.DBM -> "dBm"
            SignalUnit.PERCENT -> "نسبة مئوية"
            else -> EnStrings.signalUnitLabel(u)
        }

    override fun distanceUnitLabel(u: DistanceUnit) =
        when (u) {
            DistanceUnit.METERS -> "أمتار"
            DistanceUnit.FEET -> "أقدام"
            else -> EnStrings.distanceUnitLabel(u)
        }

    override fun speedUnitLabel(u: SpeedUnit) =
        when (u) {
            SpeedUnit.MBPS -> "ميغابت في الثانية (Mb/s)"
            SpeedUnit.MBYTES -> "ميغابايت في الثانية (MB/s)"
            else -> EnStrings.speedUnitLabel(u)
        }

    override fun fontLabel(f: FontOption) = if (f == FontOption.SYSTEM) "خط النظام" else f.label

    override fun deviceValue(v: String) =
        when (v) {
            "Charging" -> "قيد الشحن"
            "Discharging" -> "على البطارية"
            "Full" -> "ممتلئة"
            "Not charging" -> "لا يشحن"
            "Supported" -> "مدعوم"
            "Not supported" -> "غير مدعوم"
            else -> v
        }

    override fun country(s: String) =
        when (s) {
            "Global network" -> "شبكة عالمية"
            "Germany" -> "ألمانيا"
            "Sweden" -> "السويد"
            "Your own URL" -> "عنوانك الخاص"
            else -> s
        }

    override fun countryName(c: Country) = localizedCountryName(c, "ar")

    override fun languageLabel(l: AppLanguage) =
        when (l) {
            AppLanguage.SYSTEM -> "حسب النظام"
            else -> l.nativeName()
        }

    override val isRtl = true
}
