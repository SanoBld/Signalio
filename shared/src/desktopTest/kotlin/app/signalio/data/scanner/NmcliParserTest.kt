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
package app.signalio.data.scanner

import kotlin.test.Test
import kotlin.test.assertEquals

class NmcliParserTest {
    @Test
    fun parsesLine() {
        val out = "Home:AA\\:BB\\:CC\\:DD\\:EE\\:FF:5180 MHz:80:WPA2"
        val n = LinuxNmcliScanner.parse(out, 0).single()
        assertEquals("AA:BB:CC:DD:EE:FF", n.bssid)
        assertEquals(36, n.channel)
        assertEquals(-60, n.rssi)
    }
}
