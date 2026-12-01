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
package app.signalio.ui.screens.updates

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.signalio.core.update.RELEASES_PAGE
import app.signalio.core.update.ReleaseInfo
import app.signalio.core.update.UpdateState
import app.signalio.core.update.UpdateStatus
import app.signalio.core.update.assetKind
import app.signalio.core.update.formatSize
import app.signalio.core.util.APP_VERSION
import app.signalio.core.util.formatDateTime
import app.signalio.data.prefs.AppSettings
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_check
import app.signalio.shared.res.ic_close
import app.signalio.shared.res.ic_download
import app.signalio.shared.res.ic_info_outline
import app.signalio.shared.res.ic_language
import app.signalio.shared.res.ic_reset
import app.signalio.shared.res.ic_star
import app.signalio.ui.components.ExpressiveButton
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.ExpressiveOutlinedButton
import app.signalio.ui.components.ExpressiveShapes
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.SIcon
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.i18n.Strings

/** Notification text of an automatic check, in the user's language. */
fun Strings.updateNotification(r: ReleaseInfo): Pair<String, String> = updAvailable(r.version) to updNotifText

/** Content of Settings › Updates. Checks once when opened if nothing is known yet. */
@Composable
fun ColumnScope.UpdatesPage(
    updates: UpdateState,
    settings: AppSettings,
) {
    val t = LocalStrings.current
    val status by updates.status.collectAsState()
    val skipped by settings.updateSkipped.state.collectAsState()
    val last by settings.updateLastCheck.state.collectAsState()
    val auto by settings.updateAutoCheck.state.collectAsState()
    val beta by settings.updatePrereleases.state.collectAsState()
    val notify by settings.updateNotify.state.collectAsState()
    LaunchedEffect(Unit) {
        if (status == UpdateStatus.Idle ||
            status is UpdateStatus.Failed
        ) {
            updates.check(manual = true)
        }
    }

    StatusCard(status, updates, skipped)

    if (last > 0L && status !is UpdateStatus.Checking) {
        Text(
            t.updLastCheck(formatDateTime(last)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp),
        )
    }

    SettingsGroup(
        t.secUpdates,
        listOf(
            SettingRow(
                t.updAuto,
                t.updAutoDesc,
                Res.drawable.ic_reset,
                onClick = { settings.updateAutoCheck.value = !auto },
                trailing = { Switch(auto, { settings.updateAutoCheck.value = it }) },
            ),
            SettingRow(
                t.updNotify,
                t.updNotifyDesc,
                Res.drawable.ic_info_outline,
                onClick = { settings.updateNotify.value = !notify },
                trailing = { Switch(notify, { settings.updateNotify.value = it }) },
            ),
            SettingRow(
                t.updPrerelease,
                t.updPrereleaseDesc,
                Res.drawable.ic_star,
                onClick = {
                    settings.updatePrereleases.value = !beta
                    updates.check(manual = true)
                },
                trailing = {
                    Switch(beta, {
                        settings.updatePrereleases.value = it
                        updates.check(manual = true)
                    })
                },
            ),
        ),
    )
}

@Composable
private fun StatusCard(
    status: UpdateStatus,
    updates: UpdateState,
    skipped: String,
) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val uri = LocalUriHandler.current
    val available = status as? UpdateStatus.Available
    ExpressiveCard(
        Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = if (available != null) cs.primaryContainer else cs.surfaceContainerHigh,
                contentColor = if (available != null) cs.onPrimaryContainer else cs.onSurface,
            ),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(ExpressiveShapes.cookie9)
                        .background(if (available != null) cs.primary else cs.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    when (status) {
                        UpdateStatus.Checking -> LoadingIndicator(Modifier.size(36.dp))
                        is UpdateStatus.Available -> SIcon(Res.drawable.ic_download, tint = cs.onPrimary, size = 28.dp)
                        UpdateStatus.UpToDate ->
                            SIcon(
                                Res.drawable.ic_check,
                                tint = cs.onSecondaryContainer,
                                size = 28.dp,
                            )
                        else -> SIcon(Res.drawable.ic_info_outline, tint = cs.onSecondaryContainer, size = 28.dp)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        when (status) {
                            UpdateStatus.Idle, UpdateStatus.Checking -> t.updChecking
                            UpdateStatus.UpToDate -> t.updUpToDate
                            UpdateStatus.NoRelease -> t.updNoRelease
                            is UpdateStatus.Available -> t.updAvailable(status.release.version)
                            is UpdateStatus.Failed -> if (status.rateLimited) t.updRateLimited else t.updFailed
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text("${t.updInstalled} : v$APP_VERSION", style = MaterialTheme.typography.bodyMedium)
                    if (available != null) {
                        val r = available.release
                        val date = r.publishedAt.take(10)
                        Text(
                            buildString {
                                append("${t.updLatest} : v${r.version}")
                                if (date.isNotBlank()) append(" · $date")
                                if (r.prerelease) append(" · ${t.updPrereleaseTag}")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (available != null) {
                val r = available.release
                val asset = available.asset
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (asset != null) {
                        ExpressiveButton({ uri.openUri(asset.url) }) {
                            SIcon(Res.drawable.ic_download, size = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            val size = formatSize(asset.sizeBytes)
                            Text(
                                "${t.updDownload(
                                    updates.platformName,
                                )} (${assetKind(asset)}${if (size.isNotBlank()) " · $size" else ""})",
                            )
                        }
                    }
                    ExpressiveOutlinedButton({ uri.openUri(r.pageUrl) }) {
                        SIcon(Res.drawable.ic_language, size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(t.updOpenReleases)
                    }
                }
                Text(
                    when {
                        asset == null -> t.updNoAsset
                        updates.platformName == "Android" -> t.updHowToAndroid
                        else -> t.updHowToDesktop
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
                if (r.version == skipped) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t.updSkipped, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        ExpressiveTextButton({ updates.unskip() }) { Text(t.updUnskip) }
                    }
                } else {
                    ExpressiveTextButton({ updates.skip(r) }) { Text(t.updSkip) }
                }
                if (r.notes.isNotBlank()) ReleaseNotes(r.notes)
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExpressiveButton({ updates.check(manual = true) }, enabled = status != UpdateStatus.Checking) {
                        SIcon(Res.drawable.ic_reset, size = 18.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(t.updCheckNow)
                    }
                    ExpressiveOutlinedButton({ uri.openUri(RELEASES_PAGE) }) { Text(t.updOpenReleases) }
                }
            }
        }
    }
}

@Composable
private fun ReleaseNotes(markdown: String) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }
    val text = remember(markdown) { plainNotes(markdown) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(18.dp),
            ).background(cs.surface.copy(alpha = 0.6f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(t.updNotes, style = MaterialTheme.typography.labelLarge, color = cs.primary)
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurface,
            maxLines = if (expanded) Int.MAX_VALUE else 10,
            overflow = TextOverflow.Ellipsis,
        )
        if (text.lines().size > 10 || text.length > 700) {
            ExpressiveTextButton({ expanded = !expanded }) { Text(if (expanded) "−" else t.updDetails) }
        }
    }
}

/** GitHub release notes are Markdown: keep the text, drop the markup. */
private fun plainNotes(md: String): String =
    md
        .lineSequence()
        .map { line ->
            line
                .trimEnd()
                .replace(Regex("^#{1,6}\\s*"), "")
                .replace(Regex("^\\s*[-*+]\\s+"), "• ")
                .replace(Regex("\\[([^\\]]+)]\\([^)]*\\)"), "$1")
                .replace("**", "")
                .replace("__", "")
                .replace("`", "")
        }.joinToString("\n")
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()

/**
 * In-app notification shown on top of every tab when a new version is out.
 * [onDetails] opens Settings › Updates.
 */
@Composable
fun UpdateBanner(
    release: ReleaseInfo,
    updates: UpdateState,
    onDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val status by updates.status.collectAsState()
    val uri = LocalUriHandler.current
    val asset = (status as? UpdateStatus.Available)?.asset
    ExpressiveCard(
        modifier.fillMaxWidth(),
        onClick = onDetails,
        restingCorner = 22.dp,
        colors = CardDefaults.cardColors(containerColor = cs.tertiaryContainer, contentColor = cs.onTertiaryContainer),
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SIcon(Res.drawable.ic_download, size = 22.dp)
            Text(
                t.updAvailable(release.version),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (asset != null) {
                ExpressiveButton(
                    { uri.openUri(asset.url) },
                ) { Text(t.updDownload(updates.platformName).substringBefore(' ')) }
            } else {
                ExpressiveTextButton(onDetails) { Text(t.updDetails) }
            }
            androidx.compose.material3.IconButton({ updates.later(release) }) {
                SIcon(Res.drawable.ic_close, size = 20.dp)
            }
        }
    }
}
