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

import app.signalio.data.prefs.AppLanguage

/** Language name written in that language, so it stays readable whatever the current UI language is. */
fun AppLanguage.nativeName(): String =
    when (this) {
        AppLanguage.SYSTEM -> ""
        AppLanguage.ENGLISH -> "English"
        AppLanguage.FRENCH -> "Français"
        AppLanguage.SPANISH -> "Español"
        AppLanguage.PORTUGUESE -> "Português"
        AppLanguage.CHINESE -> "中文"
        AppLanguage.HINDI -> "हिन्दी"
        AppLanguage.ARABIC -> "العربية"
    }

private fun stringsForCode(code: String): Strings =
    when (code) {
        "fr" -> FrStrings
        "es" -> EsStrings
        "pt" -> PtStrings
        "zh" -> ZhStrings
        "hi" -> HiStrings
        "ar" -> ArStrings
        else -> EnStrings
    }

/** Picks the string table for the chosen language, falling back to the system language, then English. */
fun resolveStrings(lang: AppLanguage): Strings =
    when (lang) {
        AppLanguage.SYSTEM -> stringsForCode(systemLanguageCode())
        AppLanguage.ENGLISH -> EnStrings
        AppLanguage.FRENCH -> FrStrings
        AppLanguage.SPANISH -> EsStrings
        AppLanguage.PORTUGUESE -> PtStrings
        AppLanguage.CHINESE -> ZhStrings
        AppLanguage.HINDI -> HiStrings
        AppLanguage.ARABIC -> ArStrings
    }
