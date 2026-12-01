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
package app.signalio.core.util

import app.signalio.core.model.ChannelWidth
import app.signalio.core.model.WifiBand

/**
 * Wi-Fi channels allowed per country. Data ported from WiFiAnalyzer (GPL-3.0+, VREM Software Development):
 * for guidance only, regulations change; refer to the local authority (ANFR, FCC, etc.).
 */
data class Country(
    val code: String,
    val en: String,
    val fr: String,
)

object CountryChannels {
    private val etsi =
        listOf(
            "AT",
            "BE",
            "CH",
            "CY",
            "CZ",
            "DE",
            "DK",
            "EE",
            "ES",
            "FI",
            "FR",
            "GR",
            "HU",
            "IE",
            "IS",
            "IT",
            "LI",
            "LT",
            "LU",
            "LV",
            "MT",
            "NL",
            "NO",
            "PL",
            "PT",
            "RO",
            "SE",
            "SI",
            "SK",
            "IL",
        )
    private val northAmerica =
        listOf("AS", "CA", "CO", "DO", "FM", "GT", "GU", "MP", "MX", "PA", "PR", "UM", "US", "UZ", "VI")
    private val lowerSixOnly = listOf("JP", "RU", "NZ", "AU", "GL", "AE", "GB", "SG", "HK", "MO", "PH")

    private fun range(r: IntRange) = r.toList()

    private val exclude24: Map<String, List<Int>> = northAmerica.associateWith { listOf(12, 13) }

    private val exclude5: Map<String, List<Int>> =
        etsi.associateWith { listOf(177) } +
            mapOf(
                "AU" to range(120..128) + 177,
                "CA" to range(169..177),
                "GB" to range(120..128) + 177,
                "UK" to range(120..128) + 177,
                "RU" to range(96..128) + range(173..177),
                "JP" to range(149..177),
                "IN" to listOf(177),
                "SG" to range(169..177),
                "CN" to range(96..144) + range(169..177),
                "KR" to range(169..177),
                "TR" to listOf(144) + range(149..177),
                "ZA" to listOf(144) + range(149..177),
                "BR" to range(169..177),
                "TW" to range(169..177),
                "NZ" to range(169..177),
                "BH" to range(96..144) + range(169..177),
                "VN" to range(169..177),
                "ID" to range(96..144) + range(165..177),
                "PH" to range(173..177),
            )

    private val exclude6: Map<String, List<Int>> = (etsi + lowerSixOnly).associateWith { range(97..233) }

    private fun ch(
        first: Int,
        last: Int,
        step: Int,
    ) = (first..last step step).toList()

    /** Active channels per width (WiFiAnalyzer numbering: centre channel). */
    private val active: Map<WifiBand, Map<ChannelWidth, List<Int>>> =
        mapOf(
            WifiBand.GHZ_2_4 to
                mapOf(
                    ChannelWidth.MHZ_20 to range(1..13),
                    ChannelWidth.MHZ_40 to listOf(3, 7, 11),
                ),
            WifiBand.GHZ_5 to
                mapOf(
                    ChannelWidth.MHZ_20 to ch(32, 144, 4) + ch(149, 177, 4),
                    ChannelWidth.MHZ_40 to ch(38, 142, 8) + ch(151, 175, 8),
                    ChannelWidth.MHZ_80 to ch(42, 138, 16) + ch(155, 171, 16),
                    ChannelWidth.MHZ_160 to ch(50, 114, 32) + 163,
                ),
            WifiBand.GHZ_6 to
                mapOf(
                    ChannelWidth.MHZ_20 to ch(1, 233, 4),
                    ChannelWidth.MHZ_40 to ch(3, 227, 8),
                    ChannelWidth.MHZ_80 to ch(7, 215, 16),
                    ChannelWidth.MHZ_160 to ch(15, 207, 32),
                    ChannelWidth.MHZ_320 to ch(31, 191, 64),
                ),
        )

    fun widths(band: WifiBand): List<ChannelWidth> = active[band]?.keys?.toList().orEmpty()

    private fun allChannels(band: WifiBand): List<Int> =
        active[band]
            .orEmpty()
            .values
            .flatten()
            .toSortedSet()
            .toList()

    private fun excluded(
        band: WifiBand,
        code: String,
    ): List<Int> =
        when (band) {
            WifiBand.GHZ_2_4 -> exclude24[code]
            WifiBand.GHZ_5 -> exclude5[code]
            WifiBand.GHZ_6 -> exclude6[code]
            else -> null
        }.orEmpty()

    /** Every channel allowed in [country] for a band (all widths together). */
    fun channels(
        band: WifiBand,
        country: String,
    ): List<Int> =
        allChannels(band).filterNot {
            it in
                excluded(band, country.uppercase())
        }

    /** Channels allowed for a given width. */
    fun channels(
        band: WifiBand,
        width: ChannelWidth,
        country: String,
    ): List<Int> {
        val ok = channels(band, country).toSet()
        return active[band]?.get(width).orEmpty().filter { it in ok }
    }

    fun find(code: String): Country? = countries.firstOrNull { it.code.equals(code, ignoreCase = true) }

    val countries: List<Country> =
        listOf(
            Country("DZ", "Algeria", "Algérie"),
            Country("DE", "Germany", "Allemagne"),
            Country("AU", "Australia", "Australie"),
            Country("AT", "Austria", "Autriche"),
            Country("BH", "Bahrain", "Bahreïn"),
            Country("BE", "Belgium", "Belgique"),
            Country("BR", "Brazil", "Brésil"),
            Country("CA", "Canada", "Canada"),
            Country("CL", "Chile", "Chili"),
            Country("CN", "China", "Chine"),
            Country("CO", "Colombia", "Colombie"),
            Country("KR", "South Korea", "Corée du Sud"),
            Country("HR", "Croatia", "Croatie"),
            Country("CY", "Cyprus", "Chypre"),
            Country("DK", "Denmark", "Danemark"),
            Country("AE", "United Arab Emirates", "Émirats arabes unis"),
            Country("ES", "Spain", "Espagne"),
            Country("EE", "Estonia", "Estonie"),
            Country("US", "United States", "États-Unis"),
            Country("FI", "Finland", "Finlande"),
            Country("FR", "France", "France"),
            Country("GR", "Greece", "Grèce"),
            Country("HK", "Hong Kong", "Hong Kong"),
            Country("HU", "Hungary", "Hongrie"),
            Country("IN", "India", "Inde"),
            Country("ID", "Indonesia", "Indonésie"),
            Country("IE", "Ireland", "Irlande"),
            Country("IS", "Iceland", "Islande"),
            Country("IL", "Israel", "Israël"),
            Country("IT", "Italy", "Italie"),
            Country("JP", "Japan", "Japon"),
            Country("LV", "Latvia", "Lettonie"),
            Country("LI", "Liechtenstein", "Liechtenstein"),
            Country("LT", "Lithuania", "Lituanie"),
            Country("LU", "Luxembourg", "Luxembourg"),
            Country("MA", "Morocco", "Maroc"),
            Country("MT", "Malta", "Malte"),
            Country("MX", "Mexico", "Mexique"),
            Country("NO", "Norway", "Norvège"),
            Country("NZ", "New Zealand", "Nouvelle-Zélande"),
            Country("NL", "Netherlands", "Pays-Bas"),
            Country("PA", "Panama", "Panama"),
            Country("PH", "Philippines", "Philippines"),
            Country("PL", "Poland", "Pologne"),
            Country("PT", "Portugal", "Portugal"),
            Country("CZ", "Czechia", "Tchéquie"),
            Country("RO", "Romania", "Roumanie"),
            Country("GB", "United Kingdom", "Royaume-Uni"),
            Country("RU", "Russia", "Russie"),
            Country("SG", "Singapore", "Singapour"),
            Country("SK", "Slovakia", "Slovaquie"),
            Country("SI", "Slovenia", "Slovénie"),
            Country("SE", "Sweden", "Suède"),
            Country("CH", "Switzerland", "Suisse"),
            Country("TW", "Taiwan", "Taïwan"),
            Country("TN", "Tunisia", "Tunisie"),
            Country("TR", "Türkiye", "Turquie"),
            Country("UA", "Ukraine", "Ukraine"),
            Country("VN", "Vietnam", "Viêt Nam"),
            Country("ZA", "South Africa", "Afrique du Sud"),
        )
}
