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

import kotlin.test.Test
import kotlin.test.assertEquals

class ChannelsTest {
    @Test fun freqToChannel() {
        assertEquals(1, Channels.channelOf(2412))
        assertEquals(14, Channels.channelOf(2484))
        assertEquals(36, Channels.channelOf(5180))
        assertEquals(1, Channels.channelOf(5955))
    }
}
