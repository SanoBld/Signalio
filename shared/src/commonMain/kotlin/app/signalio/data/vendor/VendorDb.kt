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

/**
 * OUI -> vendor lookup, data from WiFiAnalyzer (GPL-3.0+). Format per line: NAME|PREFIXES, where
 * PREFIXES is one or more 6-hex-digit prefixes written one after the other.
 *
 * The ~40 000 prefixes are kept as a sorted [IntArray] (24-bit OUI) with a parallel index into the
 * vendor names, searched by binary search: about 320 KB instead of ~3.5 MB for a HashMap of strings.
 */
class VendorDb {
    private var keys = IntArray(0)
    private var nameIndex = IntArray(0)
    private var names: Array<String> = emptyArray()

    suspend fun load() {
        if (keys.isNotEmpty()) return
        val text = runCatching { Res.readBytes("files/oui.txt").decodeToString() }.getOrDefault("")
        val nameList = ArrayList<String>(20_000)
        var pairs = LongArray(48_000)
        var n = 0
        for (line in text.lineSequence()) {
            val i = line.lastIndexOf('|')
            if (i <= 0) continue
            val nameId = nameList.size
            nameList.add(line.substring(0, i).trim())
            val hex = line.substring(i + 1).trim()
            var p = 0
            while (p + 6 <= hex.length) {
                val oui = hex.substring(p, p + 6).toIntOrNull(16)
                if (oui != null) {
                    if (n == pairs.size) pairs = pairs.copyOf(n * 2)
                    // Sort key in the high bits, name id in the low bits.
                    pairs[n++] = (oui.toLong() shl 32) or nameId.toLong()
                }
                p += 6
            }
        }
        val sorted = pairs.copyOf(n).also { it.sort() }
        nameIndex = IntArray(n) { (sorted[it] and 0xFFFFFFFFL).toInt() }
        names = nameList.toTypedArray()
        keys = IntArray(n) { (sorted[it] ushr 32).toInt() } // published last: [load] checks it
    }

    fun lookup(bssid: String): String {
        val hex = bssid.replace(":", "").replace("-", "").uppercase()
        if (hex.length < 6) return ""
        val oui = hex.take(6).toIntOrNull(16)
        if (oui != null) {
            val k = keys
            val at = k.binarySearch(oui)
            if (at >= 0) return names[nameIndex[at]]
        }
        val second = hex[1]
        return if (second == '2' ||
            second == '6' ||
            second == 'A' ||
            second == 'E'
        ) {
            "Private (randomized address)"
        } else {
            ""
        }
    }
}
