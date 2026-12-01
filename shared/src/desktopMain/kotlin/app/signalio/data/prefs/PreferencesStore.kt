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
package app.signalio.data.prefs

import java.util.prefs.Preferences

class PreferencesStore : KeyValueStore {
    private val node: Preferences = Preferences.userRoot().node("app/signalio")

    override fun get(key: String): String? = node.get(key, null)

    override fun put(
        key: String,
        value: String,
    ) = node.put(key, value)

    override fun clear() = node.clear()

    override fun all(): Map<String, String> = node.keys().mapNotNull { k -> node.get(k, null)?.let { k to it } }.toMap()
}
