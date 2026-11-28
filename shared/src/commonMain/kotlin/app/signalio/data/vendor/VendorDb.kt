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
package app.signalio.data.vendor

import app.signalio.shared.res.Res

/** OUI -> vendor lookup, data from WiFiAnalyzer (GPL-3.0+). Format per line: NAME|PREFIX. */
class VendorDb {
    private var map: Map<String, String> = emptyMap()

    suspend fun load() {
        if (map.isNotEmpty()) return
        val text = runCatching { Res.readBytes("files/oui.txt").decodeToString() }.getOrDefault("")
        map = text.lineSequence().mapNotNull { line ->
            val i = line.lastIndexOf('|')
            if (i <= 0) null else line.substring(i + 1).trim().uppercase() to line.substring(0, i).trim()
        }.toMap()
    }

    fun lookup(bssid: String): String {
        val hex = bssid.replace(":", "").replace("-", "").uppercase()
        if (hex.length < 6) return ""
        map[hex.take(6)]?.let { return it }
        val second = hex[1]
        return if (second == '2' || second == '6' || second == 'A' || second == 'E') "Private (randomized address)" else ""
    }
}
