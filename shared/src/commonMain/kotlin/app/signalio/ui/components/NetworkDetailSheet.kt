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
package app.signalio.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.core.export.networkDetailText
import app.signalio.core.model.ScanSnapshot
import app.signalio.core.model.SignalStrength
import app.signalio.core.model.WifiBand
import app.signalio.core.model.WifiNetwork
import app.signalio.core.share.rememberShareActions
import app.signalio.core.util.Rssi
import app.signalio.core.util.distance
import app.signalio.core.util.estimateDistanceMeters
import app.signalio.core.util.formatClock
import app.signalio.core.util.parseCapabilities
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_download
import app.signalio.shared.res.ic_share
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.i18n.Strings
import app.signalio.ui.theme.LocalUnits
import app.signalio.ui.theme.forKey
import app.signalio.ui.theme.rememberSeriesPalette
import kotlin.math.abs
import kotlin.math.sqrt

private fun qualityLabel(
    s: SignalStrength,
    t: Strings,
) = when (s) {
    SignalStrength.FOUR -> t.qExcellent
    SignalStrength.THREE -> t.qGood
    SignalStrength.TWO -> t.qFair
    SignalStrength.ONE -> t.qWeak
    SignalStrength.ZERO -> t.qVeryWeak
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkDetailSheet(
    n: WifiNetwork,
    all: List<WifiNetwork>,
    history: List<ScanSnapshot>,
    favorite: Boolean,
    connected: Boolean,
    onFavorite: () -> Unit,
    onDismiss: () -> Unit,
    onSelectAp: (WifiNetwork) -> Unit = {},
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Box(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp)) {
            NetworkDetailContent(n, all, history, favorite, connected, onFavorite, onSelectAp = onSelectAp)
        }
    }
}

@Composable
fun NetworkDetailContent(
    n: WifiNetwork,
    all: List<WifiNetwork>,
    history: List<ScanSnapshot>,
    favorite: Boolean,
    connected: Boolean,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectAp: (WifiNetwork) -> Unit = {},
) {
    val u = LocalUnits.current
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val palette = rememberSeriesPalette()
    val share = rememberShareActions()
    val strength = Rssi.strength(n.rssi)
    val half = n.width.mhz / 2
    val centerFreq = if (n.centerFreq0 > 0) n.centerFreq0 else n.frequencyMhz
    val sameChannel = all.count { it.bssid != n.bssid && it.band == n.band && it.channel == n.channel }
    val reach = if (n.band == WifiBand.GHZ_2_4) 4 else 0
    val overlapping = all.count { it.bssid != n.bssid && it.band == n.band && abs(it.channel - n.channel) <= reach }
    val sameName = if (n.ssid.isBlank()) 0 else all.count { it.ssid == n.ssid }
    val sameNet = if (n.ssid.isBlank()) listOf(n) else all.filter { it.ssid == n.ssid }.ifEmpty { listOf(n) }
    val byBand = sameNet.groupBy { it.band }.toList().sortedBy { it.first.ordinal }
    val sec = parseCapabilities(n.capabilities)
    val series = history.map { snap -> snap.networks.firstOrNull { it.bssid == n.bssid }?.rssi }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(n.ssid.ifBlank { t.hiddenNetwork }, style = MaterialTheme.typography.headlineSmall)
                Text(n.bssid, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            }
            ShareMenuButton(
                listOf(
                    MenuAction(t.shareText, Res.drawable.ic_share) {
                        share.shareText(n.ssid.ifBlank { t.hiddenNetwork }, networkDetailText(n, all, u, t))
                    },
                    MenuAction(t.saveFile, Res.drawable.ic_download) {
                        share.saveFile(
                            "signalio-" +
                                n.ssid
                                    .ifBlank {
                                        n.bssid
                                    }.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".txt",
                            "text/plain",
                            networkDetailText(n, all, u, t),
                        )
                    },
                ),
            )
            FavoriteToggle(favorite, onFavorite, 26.dp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (connected) Pill(t.connectedPill, container = cs.primary, content = cs.onPrimary)
            Pill(qualityLabel(strength, t))
            Pill(n.band.label)
        }
        CollapsibleGroup(
            t.secBands,
            byBand.map { (b, list) ->
                val best = list.maxByOrNull { it.rssi } ?: n
                SettingRow(
                    title = b.label,
                    description =
                        listOf(
                            "${t.channelShort} ${best.channel}",
                            "${best.width.mhz} MHz",
                            shortStandard(best.standard),
                            t.apCount(list.size),
                        ).filter { it.isNotBlank() }.joinToString(" - "),
                    value = "${best.rssi} dBm",
                )
            },
        )
        Card(
            Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(t.signalHistory, style = MaterialTheme.typography.titleSmall)
                Sparkline(series, palette.forKey(n.bssid), Modifier.fillMaxWidth().height(90.dp))
            }
        }
        if (series.count { it != null } > 1) {
            val vals = series.filterNotNull()
            val avg = vals.average()
            val std = sqrt(vals.sumOf { (it - avg) * (it - avg) } / vals.size)
            CollapsibleGroup(
                t.statsTitle,
                listOf(
                    SettingRow(t.statMin, value = "${vals.min()} dBm", dense = true),
                    SettingRow(t.statAvg, value = "${(avg * 10).toInt() / 10.0} dBm", dense = true),
                    SettingRow(t.statMax, value = "${vals.max()} dBm", dense = true),
                    SettingRow(t.statStd, info = t.infoStd, value = "${(std * 10).toInt() / 10.0} dB", dense = true),
                    SettingRow(
                        t.statSeen,
                        value = "${vals.size}/${series.size} (${vals.size * 100 / series.size}%)",
                        dense = true,
                    ),
                ),
            )
        }
        CollapsibleGroup(
            t.secSignal,
            listOf(
                SettingRow(
                    t.strength,
                    info = t.infoStrength,
                    value = "${n.rssi} dBm / ${Rssi.percent(n.rssi)}%",
                    dense = true,
                ),
                SettingRow(t.quality, info = t.infoQuality, value = qualityLabel(strength, t), dense = true),
                SettingRow(
                    t.estDistance,
                    info = t.infoDistance,
                    value = u.distance(estimateDistanceMeters(n.rssi, n.frequencyMhz)),
                    dense = true,
                ),
                SettingRow(t.lastSeen, value = formatClock(n.timestampMs), dense = true),
            ),
        )
        CollapsibleGroup(
            t.secNetwork,
            listOf(
                SettingRow(t.vendor, info = t.infoVendor, value = n.vendor.ifBlank { t.unknown }, dense = true),
                SettingRow(
                    t.security,
                    info = t.infoSecurity,
                    value =
                        n.security.ifBlank {
                            t.unknown
                        },
                    description = n.capabilities.ifBlank { null },
                    dense = true,
                ),
                SettingRow(
                    t.wifiStandard,
                    info = t.infoStandard,
                    value = n.standard.ifBlank { t.unknown },
                    dense = true,
                ),
                SettingRow(t.apsSameName, value = "$sameName", dense = true),
            ),
        )
        if (n.capabilities.isNotBlank()) {
            CollapsibleGroup(
                t.secSecurityDetails,
                listOf(
                    SettingRow(
                        t.protocol,
                        value = sec.protocols.joinToString(", ").ifBlank { n.security },
                        dense = true,
                    ),
                    SettingRow(
                        t.authentication,
                        info = t.infoAuth,
                        value = sec.auth.joinToString(", ").ifBlank { "-" },
                        dense = true,
                    ),
                    SettingRow(
                        t.encryption,
                        info = t.infoEncryption,
                        value = sec.ciphers.joinToString(", ").ifBlank { "-" },
                        dense = true,
                    ),
                    SettingRow(t.wps, info = t.infoWps, value = if (sec.wps) t.yes else t.no, dense = true),
                ),
            )
        }
        CollapsibleGroup(
            t.secChannel,
            listOf(
                SettingRow(t.band, value = n.band.label, dense = true),
                SettingRow(t.channel, info = t.infoChannel, value = "${n.channel}", dense = true),
                SettingRow(t.frequency, value = "${n.frequencyMhz} MHz", dense = true),
                SettingRow(t.centerFreq, info = t.infoCenterFreq, value = "$centerFreq MHz", dense = true),
                SettingRow(
                    t.freqRange,
                    info = t.infoFreqRange,
                    value = "${centerFreq - half} - ${centerFreq + half} MHz",
                    dense = true,
                ),
                SettingRow(t.width, info = t.infoWidth, value = "${n.width.mhz} MHz", dense = true),
                SettingRow(t.onThisChannel, info = t.infoOnChannel, value = "$sameChannel", dense = true),
                SettingRow(t.overlapping, info = t.infoOverlap, value = "$overlapping", dense = true),
            ),
        )
        if (sameNet.size > 1) {
            CollapsibleGroup(
                t.secAccessPoints,
                sameNet.sortedByDescending { it.rssi }.map { ap ->
                    val me = ap.bssid == n.bssid
                    SettingRow(
                        title = ap.bssid + if (me) "  (${t.thisAp})" else "",
                        description =
                            listOf(ap.band.label, "${t.channelShort} ${ap.channel}", "${ap.width.mhz} MHz", ap.vendor)
                                .filter { it.isNotBlank() }
                                .joinToString(" - "),
                        value = "${ap.rssi} dBm",
                        onClick = if (me) null else ({ onSelectAp(ap) }),
                    )
                },
            )
        }
    }
}
