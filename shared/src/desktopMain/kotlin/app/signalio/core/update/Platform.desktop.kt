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

import app.signalio.core.util.APP_VERSION
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.awt.SystemTray
import java.awt.Toolkit
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.util.Timer
import kotlin.concurrent.schedule

actual fun createUpdatePlatform(): UpdatePlatform = DesktopUpdatePlatform

private object DesktopUpdatePlatform : UpdatePlatform {
    private val os = System.getProperty("os.name").orEmpty().lowercase()

    override val target: UpdateTarget =
        when {
            "win" in os -> UpdateTarget.Windows
            "mac" in os || "darwin" in os -> UpdateTarget.MacOs
            else -> UpdateTarget.Linux(linuxPackage())
        }

    override val platformName: String =
        when (target) {
            UpdateTarget.Windows -> "Windows"
            UpdateTarget.MacOs -> "macOS"
            else -> "Linux"
        }

    /** Debian/Ubuntu family installs .deb, Fedora/openSUSE/RHEL family .rpm. */
    private fun linuxPackage(): LinuxPackage {
        val osRelease = runCatching { File("/etc/os-release").readText().lowercase() }.getOrDefault("")
        val family =
            osRelease
                .lineSequence()
                .filter { it.startsWith("id=") || it.startsWith("id_like=") }
                .joinToString(" ")
        return when {
            listOf("debian", "ubuntu", "mint", "pop").any { it in family } -> LinuxPackage.DEB
            listOf("fedora", "rhel", "centos", "suse", "opensuse").any { it in family } -> LinuxPackage.RPM
            File("/usr/bin/dpkg").exists() -> LinuxPackage.DEB
            File("/usr/bin/rpm").exists() -> LinuxPackage.RPM
            else -> LinuxPackage.OTHER
        }
    }

    override suspend fun get(url: String): HttpText =
        withContext(Dispatchers.IO) {
            try {
                val c = URI(url).toURL().openConnection() as HttpURLConnection
                c.connectTimeout = 10_000
                c.readTimeout = 10_000
                c.setRequestProperty("Accept", "application/vnd.github+json")
                c.setRequestProperty("User-Agent", "Signalio/$APP_VERSION")
                val code = c.responseCode
                val stream = if (code in 200..299) c.inputStream else c.errorStream
                val body = stream?.use { it.readBytes().decodeToString() }.orEmpty()
                c.disconnect()
                HttpText(code, body)
            } catch (_: Exception) {
                HttpText(-1, "")
            }
        }

    override fun notify(
        title: String,
        text: String,
        url: String,
    ) {
        runCatching {
            if (!SystemTray.isSupported()) return
            val tray = SystemTray.getSystemTray()
            val icon =
                TrayIcon(trayImage(tray.trayIconSize.width), "Signalio").apply {
                    isImageAutoSize = true
                    // Clicking the toast (or the tray icon) opens the download.
                    addActionListener {
                        open(url)
                        runCatching { tray.remove(this) }
                    }
                }
            tray.add(icon)
            icon.displayMessage(title, text, TrayIcon.MessageType.INFO)
            // The tray icon only exists to carry the toast: take it away after a while.
            Timer("signalio-toast", true).schedule(120_000) { runCatching { tray.remove(icon) } }
        }
    }

    private fun open(url: String) {
        runCatching {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI(url))
            }
        }
    }

    private fun trayImage(size: Int): java.awt.Image {
        val res =
            Thread.currentThread().contextClassLoader?.getResource("icons/signalio.png")
                ?: DesktopUpdatePlatform::class.java.getResource("/icons/signalio.png")
        return res?.let { Toolkit.getDefaultToolkit().getImage(it) }
            ?: BufferedImage(size.coerceAtLeast(16), size.coerceAtLeast(16), BufferedImage.TYPE_INT_ARGB)
    }
}
