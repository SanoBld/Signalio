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
package app.signalio.core.update

/** Result of a plain HTTP GET: [code] is -1 when the network failed. */
class HttpText(
    val code: Int,
    val body: String,
)

/** Platform hooks used by the update checker. */
interface UpdatePlatform {
    val target: UpdateTarget

    /** Display name of the platform, e.g. "Windows", "Android". */
    val platformName: String

    suspend fun get(url: String): HttpText

    /**
     * Shows a system notification (Android notification, desktop tray toast) that opens [url] when clicked.
     * Best effort: does nothing if the system refuses (permission denied, no tray...).
     */
    fun notify(
        title: String,
        text: String,
        url: String,
    )
}

expect fun createUpdatePlatform(): UpdatePlatform
