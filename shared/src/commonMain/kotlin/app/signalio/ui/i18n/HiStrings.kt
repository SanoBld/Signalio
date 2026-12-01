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

/** Hindi strings. Any member not overridden here falls back to English. */
object HiStrings : Strings by EnStrings {
    override val accentColor = "एक्सेंट रंग"
    override val accentDesc = "सिस्टम के रंग बंद या अनुपलब्ध होने पर इस्तेमाल होता है"
    override val adapterConnected = "जुड़ा हुआ"
    override val adapterDisconnected = "जुड़ा नहीं है"
    override val alertBelow = "कनेक्शन आपकी अलर्ट सीमा से नीचे है"
    override val alertThreshold = "अलर्ट सीमा"
    override val alertsDesc = "कनेक्शन सीमा से नीचे जाने पर सूचित करें"
    override val alertsTitle = "सिग्नल अलर्ट"
    override val all = "सभी"
    override val apsSameName = "इस नाम वाले एक्सेस पॉइंट"
    override val authentication = "प्रमाणीकरण"
    override val avgSpeed = "औसत"
    override val back = "वापस"
    override val backupDesc = ""
    override val backupTitle = "बैकअप"
    override val band = "बैंड"
    override val bandsUsed = "इस्तेमाल किए गए बैंड"
    override val bestAlternative = "विकल्प"
    override val bssid = "BSSID"
    override val cancel = "रद्द करें"
    override val catAboutDesc = "संस्करण, लाइसेंस, श्रेय, रीसेट"
    override val catAppearanceDesc = "थीम, रंग, फ़ॉन्ट, भाषा, एनिमेशन"
    override val catDataDesc = "पसंदीदा और सहेजा गया डेटा"
    override val catDeviceDesc = "इस डिवाइस के कंपोनेंट, सिस्टम और नेटवर्क एडाप्टर"
    override val catScanningDesc = "रिफ़्रेश आवृत्ति, इतिहास, डिफ़ॉल्ट बैंड"
    override val catSpeedDesc = "सर्वर, अवधि, इतिहास"
    override val catUnitsDesc = "सिग्नल, दूरी और गति की इकाइयाँ"
    override val centerFreq = "केंद्र आवृत्ति"
    override val change = "बदलें"
    override val channel = "चैनल"
    override val channelShort = "चैनल"
    override val clearAction = "मिटाएँ"
    override val clearFavBody = "सभी पसंदीदा नेटवर्क हटा दिए जाएँगे।"
    override val clearFavTitle = "पसंदीदा मिटाएँ?"
    override val clearHistory = "इतिहास मिटाएँ"
    override val clearSpeedBody = "गति टेस्ट के सभी नतीजे हटा दिए जाएँगे।"
    override val clearSpeedHistory = "गति टेस्ट का इतिहास"
    override val clearSpeedHistoryDesc = "सभी सहेजे गए नतीजे हटाएँ"
    override val clearSpeedTitle = "इतिहास मिटाएँ?"
    override val close = "बंद करें"
    override val compactCards = "सघन नेटवर्क कार्ड"
    override val compactCardsDesc = "नेटवर्क कार्ड से सिग्नल बार और लेबल छिपाता है"
    override val connectedPill = "जुड़ा हुआ"
    override val connectionAtTest = "टेस्ट के दौरान कनेक्शन"
    override val connectionTitle = "कनेक्शन"
    override val copied = "कॉपी हो गया"
    override val countryDesc = "आप जहाँ हैं वहाँ अनुमत Wi-Fi चैनल तय करता है"
    override val countryNote = "WiFiAnalyzer से लिया गया सांकेतिक डेटा। नियम बदलते रहते हैं: अपने स्थानीय प्राधिकरण से जाँच लें।"
    override val countryTitle = "देश / क्षेत्र"
    override val credits = "श्रेय"
    override val creditsDesc = "हीटमैप के विचार: wifi-heatmapper और WaveScope (MIT)। फ़ॉन्ट: Inter, Maple Mono (OFL)।"
    override val customServer = "कस्टम सर्वर"
    override val dataAttribution = "नक्शे का डेटा और इमेजरी"
    override val dataUsed = "डेटा खर्च"
    override val dateLabel = "तारीख़"
    override val defaultBand = "डिफ़ॉल्ट बैंड"
    override val defaultBandDesc = "ग्राफ़ और चैनल रेटिंग में इस्तेमाल होता है"
    override val defaultMap = "हीटमैप की पृष्ठभूमि"
    override val defaultMapDesc = "हीटमैप के पीछे दिखने वाला नक्शा"
    override val deleteEntry = "यह टेस्ट हटाएँ"
    override val deviceLoading = "हार्डवेयर पढ़ा जा रहा है…"
    override val deviceRefresh = "रिफ़्रेश करें"
    override val deviceShare = "कॉपी या साझा करें"
    override val deviceUnavailable = "इस डिवाइस पर हार्डवेयर की जानकारी उपलब्ध नहीं है।"
    override val distanceDesc = "एक्सेस पॉइंट तक अनुमानित दूरी"
    override val distanceUnit = "दूरी"
    override val dns = "DNS"
    override val done = "पूरा हुआ"
    override val download = "डाउनलोड"
    override val downloadUrlLabel = "डाउनलोड का पता (एक बड़ी फ़ाइल)"
    override val dynamicColor = "सिस्टम के रंग"
    override val dynamicColorDesc = "आपके वॉलपेपर (Android) या सिस्टम के एक्सेंट रंग (Windows, macOS, Linux) से लिए गए रंग"
    override val encryption = "एन्क्रिप्शन"
    override val estDistance = "अनुमानित दूरी"
    override val exportBackup = "सेटिंग निर्यात करें"
    override val exportBackupDesc = "सेटिंग और पसंदीदा को फ़ाइल में सहेजें"
    override val exportHistory = "इतिहास निर्यात करें"
    override val exportMenu = "साझा और निर्यात करें"
    override val exportPoints = "माप निर्यात करें (CSV)"
    override val favoriteNetworks = "पसंदीदा नेटवर्क"
    override val favorites = "पसंदीदा"
    override val filterSecurity = "सुरक्षा"
    override val filterStrength = "न्यूनतम सिग्नल"
    override val font = "फ़ॉन्ट"
    override val fontDesc = "पूरे ऐप में इस्तेमाल होने वाला फ़ॉन्ट"
    override val freqRange = "आवृत्ति सीमा"
    override val frequency = "आवृत्ति"
    override val gateway = "गेटवे"
    override val hiddenNetwork = "(छिपा नेटवर्क)"
    override val hintTapCurve = "किसी नेटवर्क को उभारने के लिए वक्र या नाम पर टैप करें"
    override val historyEmpty = "आपके नतीजे यहाँ दिखेंगे।"
    override val historyLength = "इतिहास की लंबाई"
    override val historyLengthDesc = "टाइम ग्राफ़ के लिए रखे गए माप"
    override val historyTitle = "इतिहास"
    override val hmAps = "एक्सेस पॉइंट"
    override val hmBestAp = "सबसे अच्छा AP"
    override val hmChangePlan = "प्लान बदलें"
    override val hmExportCsvAll = "माप निर्यात करें (CSV, सभी AP)"
    override val hmExportProject = "प्रोजेक्ट सहेजें (JSON)"
    override val hmExportSvg = "नक्शा निर्यात करें (SVG)"
    override val hmGpsOff = "लोकेशन बंद है या अस्वीकृत है। माप हाथ से रखने के लिए नक्शे पर टैप करें।"
    override val hmHint = "ज़ूम के लिए पिंच करें या स्क्रोल करें, हिलाने के लिए खींचें।"
    override val hmMetricAvg = "औसत"
    override val hmMetricCov = "कवर किया गया"
    override val hmMetricMax = "सबसे मज़बूत"
    override val hmMetricMin = "सबसे कमज़ोर"
    override val hmNoGps = "माप रखने के लिए नक्शे पर टैप करें (इस डिवाइस में GPS नहीं है)।"
    override val hmNoReadings = "अभी तक कोई एक्सेस पॉइंट नहीं मिला।"
    override val hmOpacity = "अपारदर्शिता"
    override val hmOpenProject = "प्रोजेक्ट खोलें"
    override val hmPlan = "फ़्लोर प्लान"
    override val hmPlanInvalid = "यह इमेज पढ़ी नहीं जा सकी।"
    override val hmPlanWidth = "प्लान की चौड़ाई"
    override val hmPlanWidthDesc = "सटीक दूरी और स्केल के लिए प्लान की असली चौड़ाई मीटर में।"
    override val hmProjectInvalid = "यह फ़ाइल मान्य Signalio हीटमैप प्रोजेक्ट नहीं है।"
    override val hmRemovePlan = "प्लान हटाएँ"
    override val hmShareSummary = "सारांश साझा करें"
    override val hmTapToMeasure = "माप लेने के लिए प्लान पर अपनी जगह टैप करें। किसी बिंदु को हटाने के लिए उसे देर तक दबाएँ।"
    override val hmThreshold = "कवरेज सीमा"
    override val hmViewCoverage = "कवरेज"
    override val hmViewSignal = "सिग्नल"
    override val hmWaiting = "GPS की प्रतीक्षा है। खुले में या बड़ी खुली जगहों में बेहतर काम करता है।"
    override val hmZoomReset = "व्यू को केंद्र में लाएँ"
    override val importBackup = "सेटिंग आयात करें"
    override val importBackupDesc = "Signalio बैकअप से बहाल करें"
    override val importDoneTitle = "सेटिंग बहाल हो गईं"
    override val importFailBody = "यह फ़ाइल मान्य Signalio बैकअप नहीं है।"
    override val importFailTitle = "आयात विफल"
    override val includeHistory = "टेस्ट का इतिहास शामिल करें"
    override val includeHistoryDesc = "बैकअप में पिछले गति टेस्ट जोड़ें"
    override val infoAlertThreshold = "इसकी तुलना आपके जुड़े हुए नेटवर्क के RSSI (प्राप्त सिग्नल की ताक़त) से, dBm में की जाती है। लगभग −50 dBm उत्कृष्ट है; वीडियो कॉल और स्ट्रीमिंग के लिए −67 dBm सामान्य न्यूनतम है; −80 dBm से नीचे कनेक्शन अविश्वसनीय हो जाता है।"
    override val infoAuth = "डिवाइस अपनी पहचान कैसे साबित करते हैं: PSK साझा पासवर्ड है, SAE WPA3 का पासवर्ड एक्सचेंज है (ऑफ़लाइन अंदाज़ों से सुरक्षित), EAP / 802.1X व्यक्तिगत खातों का उपयोग करता है (कंपनी नेटवर्क)।"
    override val infoCenterFreq = "नेटवर्क द्वारा इस्तेमाल की जाने वाली आवृत्ति सीमा का मध्य बिंदु। 40 MHz या अधिक चौड़ाई वाले चैनलों में यह मुख्य चैनल की आवृत्ति से अलग होता है।"
    override val infoChannel = "चैनल किसी बैंड का क्रमांकित हिस्सा है, जिसकी आवृत्ति तय होती है: चैनल 6 की आवृत्ति 2437 MHz और चैनल 36 की 5180 MHz है। पड़ोसी नेटवर्क अलग-अलग चैनल इस्तेमाल करें तो बेहतर है।"
    override val infoCountry = "रेगुलेटरी डोमेन तय करता है कि कौन-से चैनल और अधिकतम ट्रांसमिट पावर वैध हैं। Signalio इसका उपयोग सिर्फ़ सुझाए गए चैनलों को छाँटने के लिए करता है; यह आपके Wi-Fi कार्ड या राउटर की कोई सेटिंग नहीं बदलता। डेटा सांकेतिक है: अपने स्थानीय नियामक के नियम जाँच लें।"
    override val infoDefaultBand = "चैनल ग्राफ़ और रेटिंग में सबसे पहले दिखने वाला बैंड।\n2.4 GHz: सबसे लंबी रेंज, लेकिन बहुत भीड़भाड़ वाला।\n5 GHz: तेज़, कम रेंज।\n6 GHz: Wi-Fi 6E / 7, सबसे कम भीड़, संगत हार्डवेयर चाहिए।"
    override val infoDistance = "सिग्नल और आवृत्ति से फ़्री-स्पेस पाथ लॉस मॉडल द्वारा अनुमानित। दीवारें, फ़र्नीचर और एंटीना की दिशा नतीजे को बहुत बदल देते हैं: इसे माप नहीं, मोटा अंदाज़ा समझें।"
    override val infoDynamicColor = "Android 12 और उसके बाद: रंग आपके वॉलपेपर के अनुसार बदलते हैं (Material You)।\nWindows, macOS, GNOME और KDE: रंग सिस्टम के एक्सेंट रंग के अनुसार बदलते हैं। इसे शुरू होने पर और विंडो के दोबारा फ़ोकस में आने पर पढ़ा जाता है, इसलिए सिस्टम सेटिंग में बदलाव ऐप में लौटने पर लागू हो जाता है।\n\nअगर सिस्टम का रंग पढ़ा नहीं जा सकता (जैसे किसी दूसरे Linux डेस्कटॉप पर), तो नीचे चुना गया एक्सेंट रंग इस्तेमाल होता है।"
    override val infoEncryption = "ट्रैफ़िक की सुरक्षा करने वाला एन्क्रिप्शन: CCMP (AES) मानक और सुरक्षित विकल्प है, GCMP का उपयोग WPA3 और नए मानकों में होता है, TKIP पुराना हो चुका है।"
    override val infoFreqRange = "नेटवर्क द्वारा इस्तेमाल किया गया स्पेक्ट्रम: केंद्र आवृत्ति ± आधी चौड़ाई। जब दो नेटवर्क की सीमाएँ आपस में मिलती हैं, तो वे एक-दूसरे में बाधा डालते हैं।"
    override val infoHistory = "टाइम ग्राफ़ और सिग्नल के आँकड़ों के लिए मेमोरी में रखे गए स्कैन की संख्या। कवर होने वाला समय रिफ़्रेश दर पर निर्भर है: 1 सेकंड पर 120 माप 2 मिनट के होते हैं, 5 सेकंड पर 10 मिनट के।"
    override val infoOnChannel = "उसी चैनल पर मौजूद दूसरे एक्सेस पॉइंट। वे एयरटाइम बाँटते हैं: एक समय में सिर्फ़ एक डिवाइस बोल सकता है, जिससे सबकी गति घटती है।"
    override val infoOverlap = "पास के चैनलों पर मौजूद एक्सेस पॉइंट। 2.4 GHz में चैनल 5 MHz की दूरी पर हैं पर 20 MHz चौड़े हैं: 5 से कम की दूरी वाले दो चैनल आंशिक रूप से ओवरलैप होते हैं (सिर्फ़ 1, 6 और 11 पूरी तरह अलग हैं)। आंशिक ओवरलैप से व्यवधान होता है, जो एक ही चैनल बाँटने से भी बुरा है। 5 और 6 GHz में 20 MHz चैनल ओवरलैप नहीं होते।"
    override val infoPauseBg = "कंप्यूटर पर, विंडो मिनिमाइज़ होने के दौरान कुछ भी स्कैन नहीं होता: कोई सिस्टम कमांड नहीं चलता और रेडियो को अकेला छोड़ दिया जाता है। Android पर, ऐप के स्क्रीन से हटने पर कुछ स्कैन नहीं होता। आपके लौटते ही स्कैन फिर शुरू हो जाता है।\n\nमिनिमाइज़ विंडो में रिकॉर्डिंग जारी रखने के लिए यह विकल्प बंद करें। Android वैसे भी बैकग्राउंड स्कैन को काफ़ी सीमित करता है: आपको बहुत कम नतीजे मिलेंगे।"
    override val infoQuality = "सिर्फ़ RSSI पर आधारित मूल्यांकन: −55 dBm से उत्कृष्ट, −66 से अच्छा, −77 से ठीक-ठाक, −88 से कमज़ोर, उससे नीचे बहुत कमज़ोर। असली गुणवत्ता शोर और व्यवधान पर भी निर्भर करती है, जो ज़्यादातर कार्ड नहीं बताते।"
    override val infoRefresh = "हर रिफ़्रेश पर ऐप Wi-Fi एडाप्टर से आस-पास के नेटवर्क की सूची मांगता है। «तुरंत» पिछला स्कैन ख़त्म होते ही नया स्कैन शुरू करता है (अधिकतम प्रति सेकंड 4): असली सीमा सिस्टम की है, ऐप की नहीं।\n\nAndroid: फ़ोरग्राउंड ऐप लगभग हर 2 मिनट में 4 स्कैन चला सकता है। इससे तेज़ अनुरोध अनदेखे कर दिए जाते हैं और ऐप को सिर्फ़ वही नतीजे मिलते हैं जो सिस्टम पहले से जानता है। Android 10 और उसके बाद, डेवलपर विकल्प › Wi-Fi स्कैन थ्रॉटलिंग यह पाबंदी हटा देता है।\n\nWindows: सिस्टम अपनी नेटवर्क सूची सिर्फ़ समय-समय पर अपडेट करता है (आमतौर पर कुछ सेकंड में), इसलिए ज़्यादा तेज़ रिफ़्रेश करने पर ज़्यादातर वही डेटा मिलता है।\n\nLinux (NetworkManager): हर रिफ़्रेश नया रेडियो स्कैन करवाता है, जिससे कनेक्शन कुछ पल के लिए प्रभावित हो सकता है।\n\nऊँची आवृत्ति प्रोसेसर और Wi-Fi रेडियो को लगातार व्यस्त रखती है। लंबे सत्रों के लिए 5 सेकंड या अधिक अच्छा संतुलन है।"
    override val infoSecurity = "एक्सेस पॉइंट द्वारा घोषित सुरक्षा। WPA3 (SAE) सबसे सुरक्षित है, AES वाला WPA2 अब भी ठीक है, WPA और WEP टूट चुके हैं, और «खुला» का मतलब कोई एन्क्रिप्शन नहीं। कार्ड द्वारा दी गई कच्ची क्षमता-स्ट्रिंग नाम के नीचे दिखती है।"
    override val infoStandard = "IEEE 802.11 पीढ़ी: 802.11n यानी Wi-Fi 4, ac यानी Wi-Fi 5, ax यानी Wi-Fi 6 / 6E और be यानी Wi-Fi 7। नई पीढ़ियाँ तेज़ हैं और भीड़भाड़ वाली जगहों को बेहतर संभालती हैं, पर आपके डिवाइस को भी उन्हें सपोर्ट करना होगा।"
    override val infoStd = "रिकॉर्ड किए गए इतिहास में सिग्नल का मानक विचलन। कम मान (3 dB से कम) स्थिर लिंक दिखाता है; ऊँचा मान हलचल, व्यवधान या सीमा पर पहुँचे सिग्नल का संकेत देता है।"
    override val infoStrength = "RSSI (Received Signal Strength Indicator) dBm में: एक लघुगणकीय पावर स्केल जो हमेशा ऋणात्मक होता है; 0 के जितना क़रीब, सिग्नल उतना मज़बूत। हर 3 dB की कमी पर प्राप्त पावर आधी हो जाती है।\n\nप्रतिशत = 2 × (dBm + 100), जो 0–100 % तक सीमित है। यह एक सरल अनुमान है: हर निर्माता अपना स्केल इस्तेमाल करता है।\n\nWindows पर सिस्टम सिर्फ़ गुणवत्ता का प्रतिशत देता है, जिसे Signalio गुणवत्ता / 2 − 100 से dBm में बदलता है। यह मान अनुमानित है।"
    override val infoVendor = "BSSID के पहले 3 बाइट (OUI) से निकाला गया, जो IEEE द्वारा चिप और डिवाइस निर्माताओं को दिए जाते हैं। यह रेडियो के निर्माता को दर्शाता है, ज़रूरी नहीं कि डिवाइस के ब्रांड को। निजी (रैंडम) पतों का कोई निर्माता नहीं होता।"
    override val infoWidth = "चैनल की चौड़ाई: 20, 40, 80 या 160 MHz। चौड़ा चैनल तेज़ होता है पर ज़्यादा स्पेक्ट्रम घेरता है: ज़्यादा ओवरलैप होता है और व्यवधान कम सह पाता है। 2.4 GHz में 20 MHz आमतौर पर सबसे अच्छा विकल्प है।"
    override val infoWps = "WPS (Wi-Fi Protected Setup) बटन या PIN से डिवाइस जोड़ने देता है। PIN वाली विधि में जानी-मानी खामियाँ हैं: राउटर पर WPS बंद करने की सलाह दी जाती है।"
    override val insightsTitle = "निदान"
    override val ipAddress = "IP पता"
    override val jitter = "जिटर"
    override val language = "भाषा"
    override val languageDesc = "ऐप की भाषा"
    override val lastSeen = "आख़िरी बार दिखा"
    override val license = "लाइसेंस"
    override val licenseDesc = "GPL-3.0 या बाद का। WiFiAnalyzer और Metrolist पर आधारित।"
    override val licenseNoteMetrolist = "Metrolist से व्युत्पन्न फ़ाइलें GPL-3.0 के अंतर्गत हैं: इसलिए Signalio पूरा GPL-3.0 के अंतर्गत वितरित होता है।"
    override val licensesDesc = "Signalio द्वारा इस्तेमाल किए गए प्रोजेक्ट, लाइब्रेरी, फ़ॉन्ट और डेटा"
    override val licensesIntro = "Signalio मुक्त सॉफ़्टवेयर है। यह नीचे दिए गए ओपन सोर्स कामों पर आधारित है; हर प्रोजेक्ट का अपना लाइसेंस है।"
    override val licensesTitle = "ओपन सोर्स लाइसेंस"
    override val linkSpeed = "लिंक गति"
    override val liveSpeed = "लाइव गति"
    override val macInfoBody = "Android 10 से सिस्टम ऐप्स से हार्डवेयर MAC पता छिपा देता है, और इसे खोलने वाली कोई अनुमति नहीं है। Android हर Wi-Fi नेटवर्क के लिए एक अलग निजी MAC पता भी इस्तेमाल करता है। किसी नेटवर्क का पता आप सेटिंग › Wi-Fi › आपका नेटवर्क › उन्नत › गोपनीयता / MAC पते का प्रकार में देख सकते हैं।"
    override val macInfoTitle = "MAC पता क्यों छिपा है?"
    override val macUnavailable = "MAC पता Android ने छिपा रखा है"
    override val mapOff = "नक्शा नहीं"
    override val mapPlan = "प्लान"
    override val mapSatellite = "सैटेलाइट"
    override val mapWaitingFix = "GPS लोकेशन मिलते ही नक्शा दिखेगा।"
    override val markHere = "यहाँ चिह्नित करें"
    override val measuringLatency = "लेटेंसी मापी जा रही है..."
    override val nameUnavailable = "नाम उपलब्ध नहीं (लोकेशन अनुमति ज़रूरी)"
    override val netCountLabel = "नेटवर्क"
    override val networkAdapters = "नेटवर्क एडाप्टर"
    override val networkName = "नेटवर्क"
    override val networksNearby = "आस-पास के नेटवर्क"
    override val no = "नहीं"
    override val noChannelsAllowed = "कोई चैनल अनुमत नहीं"
    override val noEthernet = "कोई ईथरनेट एडाप्टर नहीं मिला"
    override val noMatch = "कोई नेटवर्क इस फ़िल्टर से मेल नहीं खाता।"
    override val noNetworksBand = "इस बैंड में कोई नेटवर्क नहीं"
    override val noSearchResult = "आपकी खोज से कोई नेटवर्क मेल नहीं खाता"
    override val notConnected = "Wi-Fi से नहीं जुड़े हैं"
    override val notConnectedHint = "यहाँ विवरण देखने के लिए किसी नेटवर्क से जुड़ें।"
    override val onThisChannel = "इस चैनल पर नेटवर्क"
    override val openSourceLibs = "लाइब्रेरी"
    override val overlapping = "ओवरलैप करने वाले नेटवर्क"
    override val paletteStyle = "पैलेट शैली"
    override val paletteStyleDesc = "एक्सेंट से रंग बनाने का तरीका"
    override val pause = "रोकें"
    override val pauseBackground = "दिखाई न देने पर रोकें"
    override val pauseBackgroundDesc = "ऐप के मिनिमाइज़ होने या बैकग्राउंड में होने पर स्कैन बंद रहता है"
    override val peakSpeed = "चरम"
    override val ping = "पिंग"
    override val pingAvg = "पिंग - औसत"
    override val pingMax = "पिंग - अधिकतम"
    override val pingMin = "पिंग - न्यूनतम"
    override val previewBody = "आपके रंग, आकार और फ़ॉन्ट"
    override val previewTitle = "पूर्वावलोकन"
    override val protocol = "प्रोटोकॉल"
    override val publicIp = "आपका सार्वजनिक IP"
    override val pureBlack = "शुद्ध काला"
    override val pureBlackDesc = "गहरे मोड में गहरी काली पृष्ठभूमि"
    override val qExcellent = "उत्कृष्ट"
    override val qFair = "ठीक-ठाक"
    override val qGood = "अच्छी"
    override val qVeryWeak = "बहुत कमज़ोर"
    override val qWeak = "कमज़ोर"
    override val quality = "गुणवत्ता"
    override val ratingExcellent = "उत्कृष्ट"
    override val ratingFair = "ठीक-ठाक"
    override val ratingGood = "अच्छा"
    override val ratingPoor = "कमज़ोर"
    override val ready = "तैयार"
    override val recommended = "सुझाया गया"
    override val record = "रिकॉर्ड"
    override val reduceMotion = "एनिमेशन कम करें"
    override val reduceMotionDesc = "शांत और छोटे एनिमेशन"
    override val refreshHeavy = "तेज़ रिफ़्रेश में ज़्यादा बैटरी और प्रोसेसर लगता है"
    override val refreshInstant = "तुरंत"
    override val reportTitle = "Wi-Fi रिपोर्ट"
    override val resetAction = "रीसेट करें"
    override val resetBody = "सभी सेटिंग अपने डिफ़ॉल्ट मानों पर लौट जाएँगी।"
    override val resetSettings = "सेटिंग रीसेट करें"
    override val resetSettingsDesc = "सभी डिफ़ॉल्ट मान वापस लाएँ"
    override val resetTitle = "सेटिंग रीसेट करें?"
    override val resultTitle = "नतीजा"
    override val save = "सहेजें"
    override val saveCsv = "CSV के रूप में सहेजें"
    override val saveFile = "फ़ाइल में सहेजें"
    override val saveJson = "JSON के रूप में सहेजें"
    override val savePdf = "PDF रिपोर्ट सहेजें"
    override val saveSpeedHistory = "टेस्ट का इतिहास सहेजें"
    override val saveSpeedHistoryDesc = "गति टैब में हाल के नतीजे रखता है"
    override val scanInterval = "रिफ़्रेश आवृत्ति"
    override val scanIntervalDesc = "आस-पास के नेटवर्क कितनी बार दोबारा स्कैन किए जाते हैं"
    override val searchNetworks = "नेटवर्क खोजें"
    override val secAbout = "बारे में"
    override val secAccessPoints = "एक्सेस पॉइंट"
    override val secAppearance = "रूप-रंग"
    override val secBands = "इस्तेमाल किए गए बैंड"
    override val secChannel = "चैनल"
    override val secColors = "रंग"
    override val secData = "डेटा"
    override val secDevice = "मेरा डिवाइस"
    override val secLook = "शैली और एनिमेशन"
    override val secNetwork = "नेटवर्क"
    override val secScanning = "स्कैन"
    override val secSecurityDetails = "सुरक्षा विवरण"
    override val secSignal = "सिग्नल"
    override val secSpeed = "गति टेस्ट"
    override val secSpeedDetails = "विवरण"
    override val secUnits = "इकाइयाँ"
    override val security = "सुरक्षा"
    override val selectNetwork = "विवरण देखने के लिए कोई नेटवर्क चुनें"
    override val server = "सर्वर"
    override val serverHost = "सर्वर होस्ट"
    override val serverLocation = "सर्वर की जगह"
    override val sessionClear = "सत्र मिटाएँ"
    override val sessionExport = "सत्र निर्यात करें"
    override val sessionRecord = "सत्र रिकॉर्ड करें"
    override val sessionScans = "स्कैन"
    override val sessionStop = "रिकॉर्डिंग रोकें"
    override val shareCsv = "CSV के रूप में साझा करें"
    override val shareJson = "JSON के रूप में साझा करें"
    override val shareText = "टेक्स्ट के रूप में साझा करें"
    override val showHidden = "छिपे नेटवर्क दिखाएँ"
    override val showHiddenDesc = "जो नेटवर्क अपना नाम प्रसारित नहीं करते"
    override val showLess = "कम दिखाएँ"
    override val showVendor = "निर्माता दिखाएँ"
    override val showVendorDesc = "नेटवर्क कार्ड पर निर्माता का लेबल दिखाता है"
    override val signalHistory = "सिग्नल का इतिहास"
    override val signalUnit = "सिग्नल की ताक़त"
    override val sortBandAsc = "बैंड"
    override val sortBy = "इसके अनुसार क्रमबद्ध करें"
    override val sortChannelAsc = "चैनल"
    override val sortNameAsc = "नाम (A से Z)"
    override val sortSignalAsc = "सबसे कमज़ोर सिग्नल पहले"
    override val sortSignalDesc = "सबसे मज़बूत सिग्नल पहले"
    override val speedUnit = "गति"
    override val startTest = "टेस्ट शुरू करें"
    override val statAvg = "औसत"
    override val statMax = "अधिकतम"
    override val statMin = "न्यूनतम"
    override val statSeen = "स्कैन में उपस्थिति"
    override val statStd = "मानक विचलन"
    override val statsTitle = "सिग्नल के आँकड़े"
    override val stopTest = "रोकें"
    override val strength = "ताक़त"
    override val tagline = "आधुनिक Wi-Fi विश्लेषक"
    override val tapToSetUrl = "पता डालने के लिए टैप करें"
    override val testDuration = "टेस्ट की अवधि"
    override val testDurationDesc = "हर चरण के लिए (डाउनलोड, अपलोड)"
    override val testFailed = "टेस्ट विफल रहा"
    override val testServer = "टेस्ट सर्वर"
    override val testServerDesc = "जहाँ गति मापी जाती है"
    override val theme = "थीम"
    override val themeDesc = "हल्की, गहरी या सिस्टम के अनुसार"
    override val thisAp = "यह एक्सेस पॉइंट"
    override val totalTime = "कुल अवधि"
    override val tryAnotherServer = "सेटिंग में कोई दूसरा सर्वर आज़माएँ।"
    override val undo = "पूर्ववत करें"
    override val unknown = "अज्ञात"
    override val upload = "अपलोड"
    override val uploadUnsupported = "यह सर्वर अपलोड टेस्ट की अनुमति नहीं देता।"
    override val uploadUrlLabel = "अपलोड का पता (वैकल्पिक)"
    override val usage4k = "4K स्ट्रीमिंग"
    override val usageBrowse = "वेब ब्राउज़िंग"
    override val usageCalls = "वीडियो कॉल"
    override val usageGaming = "ऑनलाइन गेमिंग"
    override val usageHd = "HD वीडियो"
    override val usageTitle = "आपका कनेक्शन क्या संभाल सकता है"
    override val vendor = "निर्माता"
    override val viewAllHistory = "सब दिखाएँ"
    override val viewAvailable = "देश"
    override val viewGraph = "ग्राफ़"
    override val viewRating = "रेटिंग"
    override val viewTable = "तालिका"
    override val viewTime = "समय"
    override val warning = "ध्यान दें"
    override val width = "चौड़ाई"
    override val wifiStandard = "Wi-Fi मानक"
    override val wps = "WPS"
    override val yes = "हाँ"

    override fun strongest(
        ssid: String,
        signal: String,
    ) = "सबसे मज़बूत: $ssid ($signal)"

    override fun txRx(
        tx: Int,
        rx: Int,
    ) = "भेजना $tx / पाना $rx Mb/s"

    override fun selectedInfo(
        ssid: String,
        dbm: Int,
        ch: Int,
        width: Int,
    ) = "$ssid - $dbm dBm - चैनल $ch - $width MHz"

    override fun channelN(ch: Int) = "चैनल $ch"

    override fun apCount(n: Int) = "$n AP"

    override fun hmReady(acc: Int) = "GPS सटीकता: +/- $acc मी। रिकॉर्ड दबाएँ और चलें, या बिंदु जोड़ने के लिए टैप करें।"

    override fun uploadFailed(reason: String) = "अपलोड विफल: $reason"

    override fun samples(n: Int) = "$n माप"

    override fun seconds(n: Int) = "$n सेकंड"

    override fun importDoneBody(n: Int) = "$n मान बहाल किए गए।"

    override fun bestChannel(
        ch: Int,
        aps: Int,
        score: Float,
    ) = "सबसे अच्छा चैनल: $ch ($aps AP, स्कोर ${score.r1()})"

    override fun measurements(n: Int) = if (n <= 1) "$n माप" else "$n माप"

    override fun savedCount(n: Int) = if (n <= 1) "$n सहेजे गए" else "$n सहेजे गए"

    override fun refreshValue(sec: Int) =
        when {
            sec <= 0 -> "तुरंत"
            sec < 60 -> "$sec सेकंड"
            sec % 60 == 0 -> "${sec / 60} मिनट"
            else -> "${sec / 60} मिनट ${sec % 60} सेकंड"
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
            InsightKind.OPEN -> "खुला नेटवर्क: ${i.a}"
            InsightKind.WEAK_SECURITY -> "कमज़ोर सुरक्षा: ${i.a}"
            InsightKind.WEAK_CONNECTION -> "कमज़ोर कनेक्शन"
            InsightKind.CROWDED -> "भीड़भाड़ वाला चैनल"
            InsightKind.OVERLAP -> "ओवरलैप करने वाला चैनल"
            InsightKind.HIDDEN -> "छिपे नेटवर्क"
            InsightKind.MULTIBAND -> "मल्टी-बैंड नेटवर्क"
        }

    override fun insightDetail(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "कोई एन्क्रिप्शन नहीं: दूसरे लोग ट्रैफ़िक पढ़ सकते हैं।"
            InsightKind.WEAK_SECURITY -> "${i.b} इस्तेमाल करता है। WPA2 या WPA3 की सलाह दी जाती है।"
            InsightKind.WEAK_CONNECTION -> "आपका सिग्नल ${i.n} dBm है। राउटर के पास जाएँ।"
            InsightKind.CROWDED -> "${i.n} और नेटवर्क चैनल ${i.a} का इस्तेमाल करते हैं। चैनल टैब आज़माएँ।"
            InsightKind.OVERLAP -> "चैनल ${i.a} अपने पड़ोसी चैनलों से ओवरलैप करता है। चैनल 1, 6 और 11 ऐसा नहीं करते।"
            InsightKind.HIDDEN -> "${i.n} नेटवर्क अपना नाम प्रसारित नहीं करते।"
            InsightKind.MULTIBAND -> "${i.n} नेटवर्क कई बैंड पर उपलब्ध हैं।"
        }

    override fun tab(t: Tab) =
        when (t) {
            Tab.Networks -> "नेटवर्क"
            Tab.Channels -> "चैनल"
            Tab.Heatmap -> "नक्शा"
            Tab.Speed -> "गति"
            Tab.Settings -> "सेटिंग"
            else -> EnStrings.tab(t)
        }

    override fun deviceSection(k: DeviceSectionKind) =
        when (k) {
            DeviceSectionKind.SYSTEM -> "सिस्टम"
            DeviceSectionKind.PROCESSOR -> "प्रोसेसर"
            DeviceSectionKind.GRAPHICS -> "ग्राफ़िक्स"
            DeviceSectionKind.MEMORY -> "मेमोरी"
            DeviceSectionKind.STORAGE -> "स्टोरेज"
            DeviceSectionKind.DISPLAY -> "डिस्प्ले"
            DeviceSectionKind.BATTERY -> "बैटरी"
            DeviceSectionKind.NETWORK -> "Wi-Fi क्षमताएँ"
            else -> EnStrings.deviceSection(k)
        }

    override fun deviceField(f: DeviceField) =
        when (f) {
            DeviceField.DEVICE -> "डिवाइस"
            DeviceField.MANUFACTURER -> "निर्माता"
            DeviceField.MODEL -> "मॉडल"
            DeviceField.OS -> "ऑपरेटिंग सिस्टम"
            DeviceField.OS_VERSION -> "संस्करण"
            DeviceField.ARCHITECTURE -> "आर्किटेक्चर"
            DeviceField.KERNEL -> "कर्नल"
            DeviceField.HOSTNAME -> "कंप्यूटर का नाम"
            DeviceField.SECURITY_PATCH -> "सुरक्षा पैच"
            DeviceField.BOARD -> "मदरबोर्ड"
            DeviceField.BIOS -> "BIOS / फ़र्मवेयर"
            DeviceField.CPU -> "प्रोसेसर"
            DeviceField.CORES -> "कोर"
            DeviceField.THREADS -> "थ्रेड"
            DeviceField.MAX_FREQ -> "अधिकतम आवृत्ति"
            DeviceField.SOC -> "चिप"
            DeviceField.GPU -> "ग्राफ़िक्स कार्ड"
            DeviceField.DRIVER -> "ड्राइवर"
            DeviceField.RAM_TOTAL -> "कुल RAM"
            DeviceField.RAM_FREE -> "उपलब्ध RAM"
            DeviceField.RESOLUTION -> "रेज़ोल्यूशन"
            DeviceField.REFRESH_RATE -> "रिफ़्रेश दर"
            DeviceField.DENSITY -> "घनत्व"
            DeviceField.BATTERY_LEVEL -> "स्तर"
            DeviceField.BATTERY_STATE -> "स्थिति"
            DeviceField.BATTERY_TEMP -> "तापमान"
            DeviceField.BATTERY_TECH -> "तकनीक"
            DeviceField.WIFI_STANDARDS -> "समर्थित मानक"
            DeviceField.WIFI_BANDS -> "समर्थित बैंड"
            DeviceField.WIFI_CURRENT -> "मौजूदा कनेक्शन"
            DeviceField.WIFI_LINK -> "लिंक गति"
            DeviceField.WIFI_FEATURES -> "Wi-Fi सुविधाएँ"
            DeviceField.CELLULAR -> "सेल्युलर (4G/5G)"
            else -> EnStrings.deviceField(f)
        }

    override fun adapterType(a: AdapterType) =
        when (a) {
            AdapterType.ETHERNET -> "ईथरनेट"
            AdapterType.WIFI -> "Wi-Fi"
            AdapterType.CELLULAR -> "सेल्युलर"
            AdapterType.BLUETOOTH -> "ब्लूटूथ"
            AdapterType.OTHER -> "अन्य"
            else -> EnStrings.adapterType(a)
        }

    override fun themeModeLabel(m: ThemeMode) =
        when (m) {
            ThemeMode.SYSTEM -> "सिस्टम के अनुसार"
            ThemeMode.LIGHT -> "हल्की"
            ThemeMode.DARK -> "गहरी"
            else -> EnStrings.themeModeLabel(m)
        }

    override fun paletteLabel(p: ThemePaletteStyle) =
        when (p) {
            ThemePaletteStyle.TONAL_SPOT -> "टोनल स्पॉट"
            ThemePaletteStyle.VIBRANT -> "जीवंत"
            ThemePaletteStyle.EXPRESSIVE -> "अभिव्यंजक"
            ThemePaletteStyle.RAINBOW -> "इंद्रधनुष"
            ThemePaletteStyle.FRUIT_SALAD -> "फ्रूट सलाद"
            ThemePaletteStyle.MONOCHROME -> "एकवर्णी"
            ThemePaletteStyle.NEUTRAL -> "तटस्थ"
            ThemePaletteStyle.CONTENT -> "सामग्री"
            else -> EnStrings.paletteLabel(p)
        }

    override fun signalUnitLabel(u: SignalUnit) =
        when (u) {
            SignalUnit.DBM -> "dBm"
            SignalUnit.PERCENT -> "प्रतिशत"
            else -> EnStrings.signalUnitLabel(u)
        }

    override fun distanceUnitLabel(u: DistanceUnit) =
        when (u) {
            DistanceUnit.METERS -> "मीटर"
            DistanceUnit.FEET -> "फ़ीट"
            else -> EnStrings.distanceUnitLabel(u)
        }

    override fun speedUnitLabel(u: SpeedUnit) =
        when (u) {
            SpeedUnit.MBPS -> "मेगाबिट प्रति सेकंड (Mb/s)"
            SpeedUnit.MBYTES -> "मेगाबाइट प्रति सेकंड (MB/s)"
            else -> EnStrings.speedUnitLabel(u)
        }

    override fun fontLabel(f: FontOption) = if (f == FontOption.SYSTEM) "सिस्टम फ़ॉन्ट" else f.label

    override fun deviceValue(v: String) =
        when (v) {
            "Charging" -> "चार्ज हो रहा है"
            "Discharging" -> "बैटरी पर"
            "Full" -> "पूरा भरा"
            "Not charging" -> "चार्ज नहीं हो रहा"
            "Supported" -> "समर्थित"
            "Not supported" -> "समर्थित नहीं"
            else -> v
        }

    override fun country(s: String) =
        when (s) {
            "Global network" -> "वैश्विक नेटवर्क"
            "Germany" -> "जर्मनी"
            "Sweden" -> "स्वीडन"
            "Your own URL" -> "आपका अपना पता"
            else -> s
        }

    override fun countryName(c: Country) = localizedCountryName(c, "hi")

    override fun languageLabel(l: AppLanguage) =
        when (l) {
            AppLanguage.SYSTEM -> "सिस्टम के अनुसार"
            else -> l.nativeName()
        }
}
