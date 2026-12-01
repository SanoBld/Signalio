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
package app.signalio.ui.screens.networks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.signalio.core.share.rememberShareActions
import app.signalio.core.util.formatDateTime
import app.signalio.data.compare.CompareRow
import app.signalio.data.compare.CompareStatus
import app.signalio.data.compare.ComparisonStore
import app.signalio.data.compare.ScanReference
import app.signalio.data.compare.averageReadings
import app.signalio.data.compare.compareCsv
import app.signalio.data.compare.compareScans
import app.signalio.data.repository.ScanRepository
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_download
import app.signalio.shared.res.ic_reset
import app.signalio.ui.components.ExpressiveButton
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.ExpressiveOutlinedButton
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.SIcon
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.signalColor
import org.koin.compose.koinInject
import kotlin.math.roundToInt

/** Scans averaged for one reading: a single scan moves by several dB on its own. */
private const val AVERAGED_SCANS = 5

/** Before / after: save a reference scan, change something, then see each network's signal difference. */
@Composable
fun CompareScreen(
    modifier: Modifier = Modifier,
    repo: ScanRepository = koinInject(),
    comparison: ComparisonStore = koinInject(),
) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val share = rememberShareActions()
    val history by repo.history.collectAsState()
    val ref by comparison.reference.collectAsState()
    val latest by repo.latest.collectAsState()
    val recent = remember(history) { history.takeLast(AVERAGED_SCANS) }
    val now = remember(recent) { averageReadings(recent) }
    val summary = remember(ref, now, latest.connectedBssid) { ref?.let { compareScans(it, now, latest.connectedBssid) } }

    fun takeReference() {
        if (recent.isEmpty()) return
        comparison.save(ScanReference(latest.timestampMs, now, latest.connectedBssid))
    }

    LazyColumn(
        modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(key = "head") {
            ExpressiveCard(
                Modifier.fillMaxWidth().padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerHigh),
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val r = ref
                    if (r == null) {
                        Text(t.viewCompare, style = MaterialTheme.typography.titleMedium)
                        Text(t.cmpIntro, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    } else {
                        Text(t.cmpReference(formatDateTime(r.takenAtMs), r.readings.size), style = MaterialTheme.typography.titleMedium)
                        Text(t.cmpAveraged, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExpressiveButton({ takeReference() }, enabled = recent.isNotEmpty()) {
                            SIcon(Res.drawable.ic_reset, size = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(if (r == null) t.cmpTake else t.cmpRetake)
                        }
                        if (summary != null) {
                            ExpressiveOutlinedButton({ share.saveFile("signalio-comparison.csv", "text/csv", compareCsv(summary)) }) {
                                SIcon(Res.drawable.ic_download, size = 18.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(t.cmpExport)
                            }
                        }
                        if (r != null) ExpressiveTextButton({ comparison.clear() }) { Text(t.cmpClear) }
                    }
                    if (recent.isEmpty()) Text(t.cmpWaiting, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
            }
        }
        if (summary != null) {
            item(key = "summary") {
                FlowRow(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    summary.connected?.let { c ->
                        Tile(t.cmpConnected, c.ssid.ifBlank { c.bssid }, deltaText(c.delta), deltaColor(c.delta))
                    }
                    Tile(t.cmpMean, null, summary.meanDelta?.let { deltaText(it.roundToInt()) } ?: "–", deltaColor(summary.meanDelta?.roundToInt()))
                    Tile(t.cmpCommon, null, summary.common.toString(), null)
                    Tile(t.cmpNew, null, summary.added.toString(), null)
                    Tile(t.cmpGone, null, summary.removed.toString(), null)
                }
            }
            items(summary.rows, key = { it.bssid.lowercase() }) { row -> CompareRowView(row) }
        }
    }
}

private fun deltaText(d: Int?): String = when {
    d == null -> "–"
    d > 0 -> "+$d dB"
    else -> "$d dB"
}

/** Green when the signal got stronger, red when it got weaker, neutral within the ±2 dB noise. */
@Composable
private fun deltaColor(d: Int?): Color? = when {
    d == null || d in -2..2 -> null
    d > 0 -> signalColor(-45f)
    else -> signalColor(-95f)
}

@Composable
private fun Tile(label: String, sub: String?, value: String, accent: Color?) {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.widthIn(min = 120.dp).clip(MaterialTheme.shapes.large).background(cs.surfaceContainer).padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        if (sub != null) Text(sub, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = accent ?: cs.onSurface)
    }
}

@Composable
private fun CompareRowView(r: CompareRow) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val accent = deltaColor(r.delta)
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(cs.surfaceContainerLow).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(r.ssid.ifBlank { r.bssid }, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${r.band.label} · ch ${r.channel} · ${r.bssid}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1)
        }
        Text(
            "${r.before?.let { "$it" } ?: "–"} → ${r.after?.let { "$it" } ?: "–"} dBm",
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        val badge = when (r.status) {
            CompareStatus.NEW -> t.cmpNew
            CompareStatus.GONE -> t.cmpGone
            CompareStatus.BOTH -> deltaText(r.delta)
        }
        Text(
            badge,
            style = MaterialTheme.typography.labelLarge,
            color = accent ?: cs.onSurface,
            modifier = Modifier.clip(CircleShape).background((accent ?: cs.outline).copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
