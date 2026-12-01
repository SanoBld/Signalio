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

import androidx.compose.ui.graphics.Color
import app.signalio.data.scanner.runCommand

/**
 * Reads the operating system accent color on desktop (Windows, macOS, GNOME, KDE).
 * Returns null when it cannot be determined, so the caller falls back to the accent chosen in the app.
 * Each lookup spawns a short-lived process: cache the result and never call it from the UI thread.
 */
internal object SystemAccent {
    fun read(): Color? =
        runCatching {
            val os = System.getProperty("os.name").orEmpty().lowercase()
            when {
                "win" in os -> windows()
                "mac" in os -> macos()
                else -> linux()
            }
        }.getOrNull()

    private val hexValue = Regex("0x([0-9a-fA-F]{1,8})")

    private fun regDword(name: String): Long? {
        val out = runCommand("reg", "query", "HKCU\\Software\\Microsoft\\Windows\\DWM", "/v", name, timeoutSec = 5)
        return hexValue
            .find(out)
            ?.groupValues
            ?.get(1)
            ?.toLongOrNull(16)
    }

    /** `AccentColor` is stored as 0xAABBGGRR, `ColorizationColor` as 0xAARRGGBB. */
    private fun windows(): Color? {
        regDword("AccentColor")?.let { v ->
            return Color(
                red = (v and 0xFF).toInt(),
                green = ((v shr 8) and 0xFF).toInt(),
                blue = ((v shr 16) and 0xFF).toInt(),
            )
        }
        regDword("ColorizationColor")?.let { v ->
            return Color(
                red = ((v shr 16) and 0xFF).toInt(),
                green = ((v shr 8) and 0xFF).toInt(),
                blue = (v and 0xFF).toInt(),
            )
        }
        return null
    }

    /** `AppleAccentColor` is absent when the default (multicolor / blue) accent is used. */
    private fun macos(): Color {
        val out = runCommand("defaults", "read", "-g", "AppleAccentColor", timeoutSec = 5).trim()
        return when (out.toIntOrNull()) {
            -1 -> Color(0xFF8E8E93)
            0 -> Color(0xFFFF3B30)
            1 -> Color(0xFFFF9500)
            2 -> Color(0xFFFFCC00)
            3 -> Color(0xFF34C759)
            5 -> Color(0xFFAF52DE)
            6 -> Color(0xFFFF2D92)
            else -> Color(0xFF007AFF)
        }
    }

    private fun linux(): Color? {
        // GNOME 47+ exposes a named accent color.
        val gnome =
            runCommand("gsettings", "get", "org.gnome.desktop.interface", "accent-color", timeoutSec = 5)
                .trim()
                .trim('\'')
        gnomeAccent[gnome]?.let { return it }
        // KDE Plasma stores the accent as "r,g,b" (empty when it follows the color scheme).
        for (tool in listOf("kreadconfig6", "kreadconfig5")) {
            val rgb =
                runCommand(tool, "--group", "General", "--key", "AccentColor", timeoutSec = 5)
                    .trim()
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
            if (rgb.size == 3 && rgb.all { it in 0..255 }) return Color(rgb[0], rgb[1], rgb[2])
        }
        return null
    }

    private val gnomeAccent =
        mapOf(
            "blue" to Color(0xFF3584E4),
            "teal" to Color(0xFF2190A4),
            "green" to Color(0xFF3A944A),
            "yellow" to Color(0xFFC88800),
            "orange" to Color(0xFFED5B00),
            "red" to Color(0xFFE62D42),
            "pink" to Color(0xFFD56199),
            "purple" to Color(0xFF9141AC),
            "slate" to Color(0xFF6F8396),
        )
}
