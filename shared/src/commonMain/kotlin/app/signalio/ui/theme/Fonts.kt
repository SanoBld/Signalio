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
package app.signalio.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import app.signalio.data.prefs.FontOption
import app.signalio.shared.res.Res
import app.signalio.shared.res.flex_regular
import app.signalio.shared.res.inter_bold
import app.signalio.shared.res.inter_regular
import app.signalio.shared.res.inter_semibold
import app.signalio.shared.res.maple_mono_bold
import app.signalio.shared.res.maple_mono_regular
import org.jetbrains.compose.resources.Font

@Composable
fun appFontFamily(option: FontOption): FontFamily =
    when (option) {
        FontOption.SYSTEM -> FontFamily.Default
        FontOption.INTER ->
            FontFamily(
                Font(Res.font.inter_regular, FontWeight.Normal),
                Font(Res.font.inter_semibold, FontWeight.SemiBold),
                Font(Res.font.inter_bold, FontWeight.Bold),
            )
        FontOption.FLEX -> FontFamily(Font(Res.font.flex_regular, FontWeight.Normal))
        FontOption.MAPLE_MONO ->
            FontFamily(
                Font(Res.font.maple_mono_regular, FontWeight.Normal),
                Font(Res.font.maple_mono_bold, FontWeight.Bold),
            )
    }

/** Same scale as Metrolist: bold display/headline, semi-bold titles and labels. */
fun signalioTypography(family: FontFamily): Typography {
    val b = Typography()

    fun TextStyle.f(w: FontWeight? = null) = copy(fontFamily = family, fontWeight = w ?: fontWeight)
    return Typography(
        displayLarge = b.displayLarge.f(FontWeight.Bold),
        displayMedium = b.displayMedium.f(FontWeight.Bold),
        displaySmall = b.displaySmall.f(FontWeight.Bold),
        headlineLarge = b.headlineLarge.f(FontWeight.Bold),
        headlineMedium = b.headlineMedium.f(FontWeight.Bold),
        headlineSmall = b.headlineSmall.f(FontWeight.SemiBold),
        titleLarge = b.titleLarge.f(FontWeight.SemiBold),
        titleMedium = b.titleMedium.f(FontWeight.SemiBold),
        titleSmall = b.titleSmall.f(FontWeight.SemiBold),
        bodyLarge = b.bodyLarge.f(),
        bodyMedium = b.bodyMedium.f(),
        bodySmall = b.bodySmall.f(),
        labelLarge = b.labelLarge.f(FontWeight.SemiBold),
        labelMedium = b.labelMedium.f(FontWeight.SemiBold),
        labelSmall = b.labelSmall.f(FontWeight.Medium),
    )
}
