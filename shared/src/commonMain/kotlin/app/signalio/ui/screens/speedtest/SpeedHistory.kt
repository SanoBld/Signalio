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
package app.signalio.ui.screens.speedtest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.core.export.speedHistoryCsv
import app.signalio.core.export.speedHistoryText
import app.signalio.core.export.speedResultText
import app.signalio.core.share.rememberShareActions
import app.signalio.core.util.UnitPrefs
import app.signalio.core.util.formatDateTime
import app.signalio.core.util.formatFullDateTime
import app.signalio.core.util.speed
import app.signalio.core.util.speedNumber
import app.signalio.core.util.speedUnit
import app.signalio.data.prefs.AppSettings
import app.signalio.data.speedtest.SpeedResult
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_delete
import app.signalio.shared.res.ic_download
import app.signalio.shared.res.ic_history
import app.signalio.shared.res.ic_share
import app.signalio.ui.components.CollapsibleGroup
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.MenuAction
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.ShareMenuButton
import app.signalio.ui.i18n.Strings

@Composable
internal fun SpeedHistory(
    settings: AppSettings,
    history: List<SpeedResult>,
    u: UnitPrefs,
    t: Strings,
) {
    if (history.isEmpty()) {
        Text(
            t.historyEmpty,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    val share = rememberShareActions()
    var all by remember { mutableStateOf(false) }
    var detail by remember { mutableStateOf<Long?>(null) }
    val shown = if (all) history else history.take(5)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            t.historyTitle,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        ShareMenuButton(
            listOf(
                MenuAction(
                    t.shareText,
                    Res.drawable.ic_share,
                ) { share.shareText("Signalio", speedHistoryText(history, u, t)) },
                MenuAction(
                    t.shareCsv,
                    Res.drawable.ic_share,
                ) { share.shareText("Signalio CSV", speedHistoryCsv(history)) },
                MenuAction(t.saveCsv, Res.drawable.ic_download) {
                    share.saveFile("signalio-speed-history.csv", "text/csv", speedHistoryCsv(history))
                },
                MenuAction(t.saveJson, Res.drawable.ic_download) {
                    share.saveFile(
                        "signalio-speed-history.json",
                        "application/json",
                        app.signalio.core.export
                            .speedHistoryJson(history),
                    )
                },
            ),
        )
    }
    app.signalio.ui.components.SettingsGroup(
        "",
        shown.map { r ->
            SettingRow(
                title = "${t.download} ${u.speedNumber(r.down)} / ${t.upload} ${u.speedNumber(r.up)} ${u.speedUnit()}",
                description = "${formatDateTime(r.ts)} - ${r.ssid.ifBlank { r.server }} - ${t.ping} ${r.pingMs} ms",
                icon = Res.drawable.ic_history,
                chevron = true,
                dense = true,
                onClick = { detail = r.ts },
            )
        },
    )
    Row {
        if (history.size > 5) ExpressiveTextButton({ all = !all }) { Text(if (all) t.showLess else t.viewAllHistory) }
        ExpressiveTextButton({ settings.speedHistory.value = emptyList() }) { Text(t.clearHistory) }
    }
    val r = history.firstOrNull { it.ts == detail }
    if (r != null) {
        SpeedDetailSheet(r, u, t, onDismiss = { detail = null }, onDelete = {
            settings.speedHistory.value = settings.speedHistory.value.filter { it.ts != r.ts }
            detail = null
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedDetailSheet(
    r: SpeedResult,
    u: UnitPrefs,
    t: Strings,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val share = rememberShareActions()
    val text = speedResultText(r, u, t)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(t.secSpeedDetails, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        formatFullDateTime(r.ts),
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
                ShareMenuButton(
                    listOf(
                        MenuAction(t.shareText, Res.drawable.ic_share) { share.shareText("Signalio", text) },
                        MenuAction(
                            t.saveFile,
                            Res.drawable.ic_download,
                        ) { share.saveFile("signalio-speed-${r.ts}.txt", "text/plain", text) },
                        MenuAction(t.deleteEntry, Res.drawable.ic_delete) { onDelete() },
                    ),
                )
            }
            ExpressiveCard(
                Modifier.fillMaxWidth(),
                restingCorner = 32.dp,
                colors =
                    CardDefaults.cardColors(
                        containerColor = cs.tertiaryContainer,
                        contentColor = cs.onTertiaryContainer,
                    ),
            ) {
                Row(Modifier.padding(20.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(t.download, style = MaterialTheme.typography.labelLarge)
                        Text(u.speedNumber(r.down), style = MaterialTheme.typography.displaySmall)
                        Text(u.speedUnit(), style = MaterialTheme.typography.titleSmall)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(t.upload, style = MaterialTheme.typography.labelLarge)
                        Text(if (r.up > 0f) u.speedNumber(r.up) else "-", style = MaterialTheme.typography.displaySmall)
                        Text(u.speedUnit(), style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            if (r.downSamples.size > 1 || r.upSamples.size > 1) {
                SpeedChart(r.downSamples, r.upSamples, cs.primary, cs.tertiary, Modifier.fillMaxWidth().height(90.dp))
            }
            val rows =
                buildList {
                    add(SettingRow(t.server, value = r.server, dense = true))
                    if (r.serverHost.isNotBlank()) add(SettingRow(t.serverHost, value = r.serverHost, dense = true))
                    if (r.serverColo.isNotBlank()) add(SettingRow(t.serverLocation, value = r.serverColo, dense = true))
                    if (r.publicIp.isNotBlank()) add(SettingRow(t.publicIp, value = r.publicIp, dense = true))
                    add(SettingRow(t.ping, value = "${r.pingMs} ms", dense = true))
                    add(SettingRow(t.jitter, value = "${r.jitterMs} ms", dense = true))
                    if (r.pingMin > 0) add(SettingRow(t.pingMin, value = "${r.pingMin} ms", dense = true))
                    if (r.pingAvg > 0) add(SettingRow(t.pingAvg, value = "${r.pingAvg} ms", dense = true))
                    if (r.pingMax > 0) add(SettingRow(t.pingMax, value = "${r.pingMax} ms", dense = true))
                    if (r.downPeak >
                        0f
                    ) {
                        add(SettingRow("${t.download} - ${t.peakSpeed}", value = u.speed(r.downPeak), dense = true))
                    }
                    if (r.downBytes >
                        0L
                    ) {
                        add(SettingRow("${t.download} - ${t.dataUsed}", value = t.dataSize(r.downBytes), dense = true))
                    }
                    if (r.upPeak >
                        0f
                    ) {
                        add(SettingRow("${t.upload} - ${t.peakSpeed}", value = u.speed(r.upPeak), dense = true))
                    }
                    if (r.upBytes >
                        0L
                    ) {
                        add(SettingRow("${t.upload} - ${t.dataUsed}", value = t.dataSize(r.upBytes), dense = true))
                    }
                    if (r.durationMs >
                        0L
                    ) {
                        add(SettingRow(t.totalTime, value = "${r.durationMs / 100 / 10.0} s", dense = true))
                    }
                }
            CollapsibleGroup(t.secSpeedDetails, rows)
            if (r.ssid.isNotBlank() || r.bssid.isNotBlank()) {
                CollapsibleGroup(
                    t.connectionAtTest,
                    buildList {
                        if (r.ssid.isNotBlank()) add(SettingRow(t.networkName, value = r.ssid, dense = true))
                        if (r.bssid.isNotBlank()) add(SettingRow("BSSID", value = r.bssid, dense = true))
                        if (r.band.isNotBlank()) add(SettingRow(t.band, value = r.band, dense = true))
                        if (r.channel > 0) add(SettingRow(t.channel, value = "${r.channel}", dense = true))
                        if (r.rssi != 0) add(SettingRow(t.strength, value = "${r.rssi} dBm", dense = true))
                        if (r.linkMbps > 0) add(SettingRow(t.linkSpeed, value = "${r.linkMbps} Mbps", dense = true))
                        if (r.standard.isNotBlank()) add(SettingRow(t.wifiStandard, value = r.standard, dense = true))
                    },
                )
            }
        }
    }
}
