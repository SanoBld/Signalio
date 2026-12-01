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

import android.content.Context

class SharedPrefsStore(
    context: Context,
) : KeyValueStore {
    private val sp = context.applicationContext.getSharedPreferences("signalio", Context.MODE_PRIVATE)

    override fun get(key: String): String? = sp.getString(key, null)

    override fun put(
        key: String,
        value: String,
    ) = sp.edit().putString(key, value).apply()

    override fun clear() = sp.edit().clear().apply()

    override fun all(): Map<String, String> = sp.all.mapNotNull { (k, v) -> (v as? String)?.let { k to it } }.toMap()
}
