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

data class SecurityDetails(
    val protocols: List<String>,
    val auth: List<String>,
    val ciphers: List<String>,
    val wps: Boolean,
)

/** Parses an Android-style capabilities string such as [WPA2-PSK-CCMP][RSN-SAE-CCMP][ESS][WPS]. */
fun parseCapabilities(caps: String): SecurityDetails {
    val tokens = Regex("\\[([^\\]]*)\\]").findAll(caps).map { it.groupValues[1].uppercase() }.toList()
    val protocols = linkedSetOf<String>()
    val auth = linkedSetOf<String>()
    val ciphers = linkedSetOf<String>()
    tokens.forEach { u ->
        when {
            u.startsWith("WPA3") -> protocols += "WPA3"
            u.startsWith("WPA2") -> protocols += "WPA2"
            u.startsWith("RSN") -> {
                if ("SAE" in u) protocols += "WPA3"
                if ("SAE" !in u || "PSK" in u) protocols += "WPA2"
            }
            u.startsWith("WPA") -> protocols += "WPA"
            u.startsWith("WEP") -> protocols += "WEP"
        }
        if ("PSK" in u) auth += "PSK"
        if ("SAE" in u) auth += "SAE (WPA3)"
        if ("EAP" in u || "802.1X" in u) auth += "EAP (Enterprise)"
        if ("OWE" in u) auth += "OWE"
        if ("CCMP" in u) ciphers += "CCMP (AES)"
        if ("GCMP" in u) ciphers += "GCMP"
        if ("TKIP" in u) ciphers += "TKIP"
    }
    return SecurityDetails(protocols.toList(), auth.toList(), ciphers.toList(), tokens.any { it.startsWith("WPS") })
}
