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

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

const val REPO_SLUG = "SanoBld/Signalio"
const val RELEASES_PAGE = "https://github.com/$REPO_SLUG/releases"
const val RELEASES_API = "https://api.github.com/repos/$REPO_SLUG/releases?per_page=15"

/** What the running build can install, used to pick the right file of a release. */
sealed interface UpdateTarget {
    /** [abis] in preference order (Build.SUPPORTED_ABIS). */
    data class Android(
        val abis: List<String>,
    ) : UpdateTarget

    data object Windows : UpdateTarget

    data object MacOs : UpdateTarget

    data class Linux(
        val packageKind: LinuxPackage,
    ) : UpdateTarget
}

enum class LinuxPackage { DEB, RPM, OTHER }

data class ReleaseAsset(
    val name: String,
    val url: String,
    val sizeBytes: Long,
)

data class ReleaseInfo(
    val version: String,
    val tag: String,
    val title: String,
    val notes: String,
    val pageUrl: String,
    val publishedAt: String,
    val prerelease: Boolean,
    val assets: List<ReleaseAsset>,
)

@Serializable
private class GhAsset(
    val name: String = "",
    @SerialName("browser_download_url") val url: String = "",
    val size: Long = 0,
)

@Serializable
private class GhRelease(
    @SerialName("tag_name") val tag: String = "",
    val name: String? = null,
    val body: String? = null,
    @SerialName("html_url") val htmlUrl: String = "",
    @SerialName("published_at") val publishedAt: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    val assets: List<GhAsset> = emptyList(),
)

private val json =
    Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

/** Parses the GitHub "list releases" JSON. Drafts are dropped; invalid JSON throws. */
fun parseReleases(body: String): List<ReleaseInfo> =
    json
        .decodeFromString<List<GhRelease>>(body)
        .filter { !it.draft && it.tag.isNotBlank() }
        .map { r ->
            ReleaseInfo(
                version =
                    r.tag
                        .trim()
                        .removePrefix("v")
                        .removePrefix("V"),
                tag = r.tag,
                title = r.name?.takeIf { it.isNotBlank() } ?: r.tag,
                notes = r.body.orEmpty().trim(),
                pageUrl = r.htmlUrl.ifBlank { RELEASES_PAGE },
                publishedAt = r.publishedAt.orEmpty(),
                prerelease = r.prerelease,
                assets = r.assets.filter { it.url.isNotBlank() }.map { ReleaseAsset(it.name, it.url, it.size) },
            )
        }

/** The newest release the user may install, or null if none is published. */
fun newestRelease(
    all: List<ReleaseInfo>,
    includePrereleases: Boolean,
): ReleaseInfo? =
    all.filter { includePrereleases || !it.prerelease }.maxWithOrNull { a, b -> compareVersions(a.version, b.version) }

/**
 * Semantic-version comparison ("1.10.0" > "1.9.2", "1.2.0" > "1.2.0-beta.3").
 * Missing parts count as 0, non-numeric parts are ignored in the numeric core.
 */
fun compareVersions(
    a: String,
    b: String,
): Int {
    fun split(v: String): Pair<List<Int>, String> {
        val clean =
            v
                .trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('+')
        val core = clean.substringBefore('-')
        val pre = if ('-' in clean) clean.substringAfter('-') else ""
        return core.split('.').map { part -> part.takeWhile(Char::isDigit).toIntOrNull() ?: 0 } to pre
    }
    val (ca, pa) = split(a)
    val (cb, pb) = split(b)
    for (i in 0 until maxOf(ca.size, cb.size)) {
        val d = ca.getOrElse(i) { 0 }.compareTo(cb.getOrElse(i) { 0 })
        if (d != 0) return d
    }
    return when {
        pa == pb -> 0
        pa.isEmpty() -> 1 // a final release beats its pre-releases
        pb.isEmpty() -> -1
        else -> comparePre(pa, pb)
    }
}

private fun comparePre(
    a: String,
    b: String,
): Int {
    val xa = a.split('.')
    val xb = b.split('.')
    for (i in 0 until maxOf(xa.size, xb.size)) {
        val sa = xa.getOrNull(i) ?: return -1
        val sb = xb.getOrNull(i) ?: return 1
        val na = sa.toIntOrNull()
        val nb = sb.toIntOrNull()
        val d =
            when {
                na != null && nb != null -> na.compareTo(nb)
                na != null -> -1
                nb != null -> 1
                else -> sa.compareTo(sb)
            }
        if (d != 0) return d
    }
    return 0
}

/** Picks the installer of [release] matching [target], or null (the release page is offered instead). */
fun pickAsset(
    release: ReleaseInfo,
    target: UpdateTarget,
): ReleaseAsset? {
    val files = release.assets

    fun ext(vararg e: String) = files.filter { a -> e.any { a.name.endsWith(it, ignoreCase = true) } }
    return when (target) {
        is UpdateTarget.Android -> {
            // Debug builds use another application id: never offer them as an update.
            val apks = ext(".apk").filterNot { it.name.contains("debug", ignoreCase = true) }
            apks.maxByOrNull { a ->
                val n = a.name.lowercase()
                val abiRank = target.abis.indexOfFirst { it.isNotBlank() && it.lowercase() in n }
                var score =
                    when {
                        abiRank >= 0 -> 40 - abiRank
                        "universal" in n -> 20
                        else -> 10
                    }
                if ("unsigned" in n) score -= 30
                score
            }
        }
        UpdateTarget.Windows -> ext(".exe").firstOrNull() ?: ext(".msi").firstOrNull()
        UpdateTarget.MacOs -> ext(".dmg").firstOrNull() ?: ext(".pkg").firstOrNull()
        is UpdateTarget.Linux ->
            when (target.packageKind) {
                LinuxPackage.DEB -> ext(".deb").firstOrNull()
                LinuxPackage.RPM -> ext(".rpm").firstOrNull()
                LinuxPackage.OTHER -> null
            } ?: ext(".AppImage").firstOrNull() ?: ext(".deb").firstOrNull()
    }
}

/** Short label of a file kind for buttons, e.g. "APK", "EXE", "DMG". */
fun assetKind(asset: ReleaseAsset): String = asset.name.substringAfterLast('.', "").uppercase()

/** "12.4 MB" style size. */
fun formatSize(bytes: Long): String {
    if (bytes <= 0) return ""
    val mb = bytes / 1_048_576.0
    return if (mb >= 1) "${(mb * 10).toLong() / 10.0} MB" else "${bytes / 1024} KB"
}
