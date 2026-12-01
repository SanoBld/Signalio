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

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReleasesTest {
    @Test
    fun versionsCompareNumerically() {
        assertTrue(compareVersions("1.10.0", "1.9.9") > 0)
        assertTrue(compareVersions("v0.2.0", "0.1.0") > 0)
        assertEquals(0, compareVersions("1.2", "1.2.0"))
        assertTrue(compareVersions("1.2.0", "1.2.0-beta.3") > 0)
        assertTrue(compareVersions("1.2.0-beta.10", "1.2.0-beta.9") > 0)
        assertTrue(compareVersions("1.2.0-rc.1", "1.2.0-beta.4") > 0)
    }

    private fun release(vararg files: String) =
        ReleaseInfo(
            "1.0.0",
            "v1.0.0",
            "1.0.0",
            "",
            "page",
            "",
            false,
            files.map { ReleaseAsset(it, "https://x/$it", 1) },
        )

    @Test
    fun picksTheRightInstaller() {
        val r =
            release(
                "androidApp-arm64-v8a-release.apk",
                "androidApp-universal-release.apk",
                "androidApp-universal-debug.apk",
                "Signalio-1.0.5.exe",
                "Signalio-1.0.5.msi",
                "Signalio-1.0.5.dmg",
                "signalio_1.0.5_amd64.deb",
                "signalio-1.0.5.x86_64.rpm",
            )
        assertEquals("androidApp-arm64-v8a-release.apk", pickAsset(r, UpdateTarget.Android(listOf("arm64-v8a")))?.name)
        assertEquals("androidApp-universal-release.apk", pickAsset(r, UpdateTarget.Android(listOf("riscv64")))?.name)
        assertEquals("Signalio-1.0.5.exe", pickAsset(r, UpdateTarget.Windows)?.name)
        assertEquals("Signalio-1.0.5.dmg", pickAsset(r, UpdateTarget.MacOs)?.name)
        assertEquals("signalio-1.0.5.x86_64.rpm", pickAsset(r, UpdateTarget.Linux(LinuxPackage.RPM))?.name)
        assertEquals("signalio_1.0.5_amd64.deb", pickAsset(r, UpdateTarget.Linux(LinuxPackage.OTHER))?.name)
        assertNull(pickAsset(release("notes.txt"), UpdateTarget.Windows))
    }

    @Test
    fun parsesGithubJsonAndSkipsDrafts() {
        val json =
            """
            [
              {"tag_name":"v0.3.0-beta.1","name":"Beta","prerelease":true,"draft":false,"html_url":"h3","assets":[]},
              {"tag_name":"v0.2.0","name":"","prerelease":false,"draft":false,"html_url":"h2","body":"## New",
               "published_at":"2026-12-01T10:00:00Z","assets":[{"name":"a.apk","browser_download_url":"u","size":5}]},
              {"tag_name":"v9.0.0","draft":true,"assets":[]}
            ]
            """.trimIndent()
        val list = parseReleases(json)
        assertEquals(2, list.size)
        assertEquals("0.2.0", newestRelease(list, includePrereleases = false)?.version)
        assertEquals("0.3.0-beta.1", newestRelease(list, includePrereleases = true)?.version)
        assertEquals("v0.2.0", list[1].title) // blank name falls back to the tag
    }
}
