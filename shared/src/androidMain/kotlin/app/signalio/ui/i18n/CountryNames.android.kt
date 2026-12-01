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
import java.util.Locale

actual fun localizedCountryName(
    c: Country,
    languageCode: String,
): String {
    val name = Locale("", c.code).getDisplayCountry(Locale.forLanguageTag(languageCode))
    // Unknown codes come back as the code itself: keep the English name in that case.
    return if (name.isBlank() || name.equals(c.code, ignoreCase = true)) c.en else name
}
