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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import app.signalio.ui.components.CookieBadge
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.FitText
import app.signalio.ui.components.SIcon
import app.signalio.ui.components.StatTile
import app.signalio.ui.components.segmentedGroupShape
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalIsWide
import app.signalio.ui.theme.LocalUnits
import app.signalio.ui.theme.signalColor
import app.signalio.core.util.signal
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
    val summary =
        remember(ref, now, latest.connectedBssid) { ref?.let { compareScans(it, now, latest.connectedBssid) } }

    fun takeReference() {
        if (recent.isEmpty()) return
        comparison.save(ScanReference(latest.timestampMs, now, latest.connectedBssid))
    }

    LazyColumn(
        modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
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
                        Text(
                            t.cmpReference(formatDateTime(r.takenAtMs), r.readings.size),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(t.cmpAveraged, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ExpressiveButton({ takeReference() }, enabled = recent.isNotEmpty()) {
                            SIcon(Res.drawable.ic_reset, size = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(if (r == null) t.cmpTake else t.cmpRetake)
                        }
                        if (summary != null) {
                            ExpressiveOutlinedButton(
                                { share.saveFile("signalio-comparison.csv", "text/csv", compareCsv(summary)) },
                            ) {
                                SIcon(Res.drawable.ic_download, size = 18.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(t.cmpExport)
                            }
                        }
                        if (r != null) ExpressiveTextButton({ comparison.clear() }) { Text(t.cmpClear) }
                    }
                    if (recent.isEmpty()) {
                        Text(
                            t.cmpWaiting,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        if (summary != null) {
            item(key = "summary") {
                val tiles =
                    buildList<Triple<String, String, Color?>> {
                        summary.connected?.let { c ->
                            add(Triple(t.cmpConnected, deltaText(c.delta), deltaColor(c.delta)))
                        }
                        add(
                            Triple(
                                t.cmpMean,
                                summary.meanDelta?.let { deltaText(it.roundToInt()) } ?: "–",
                                deltaColor(summary.meanDelta?.roundToInt()),
                            ),
                        )
                        add(Triple(t.cmpCommon, summary.common.toString(), null))
                        add(Triple(t.cmpNew, summary.added.toString(), null))
                        add(Triple(t.cmpGone, summary.removed.toString(), null))
                    }
                FlowRow(
                    Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = if (LocalIsWide.current) 5 else 2,
                ) {
                    tiles.forEach { (label, value, accent) ->
                        StatTile(label, value, Modifier.weight(1f), accent = accent)
                    }
                }
            }
            itemsIndexed(summary.rows, key = { _, r -> r.bssid.lowercase() }) { i, row ->
                CompareRowView(row, first = i == 0, last = i == summary.rows.lastIndex)
            }
        }
    }
}

private fun deltaText(d: Int?): String =
    when {
        d == null -> "–"
        d > 0 -> "+$d dB"
        else -> "$d dB"
    }

/** Green when the signal got stronger, red when it got weaker, neutral within the ±2 dB noise. */
@Composable
private fun deltaColor(d: Int?): Color? =
    when {
        d == null || d in -2..2 -> null
        d > 0 -> signalColor(-45f)
        else -> signalColor(-95f)
    }

@Composable
private fun CompareRowView(
    r: CompareRow,
    first: Boolean,
    last: Boolean,
) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val u = LocalUnits.current
    val accent = deltaColor(r.delta)
    val badge =
        when (r.status) {
            CompareStatus.NEW -> "+"
            CompareStatus.GONE -> "–"
            CompareStatus.BOTH -> deltaText(r.delta)
        }
    val shape = segmentedGroupShape(first, last, pressed = false)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(cs.surfaceContainerHigh).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CookieBadge(container = (accent ?: cs.outline).copy(alpha = 0.18f)) {
            FitText(
                badge.removeSuffix(" dB"),
                Modifier.padding(horizontal = 6.dp),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent ?: cs.onSurface,
                minSize = 8f,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                r.ssid.ifBlank { r.bssid },
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOfNotNull(
                    when (r.status) {
                        CompareStatus.NEW -> t.cmpNew
                        CompareStatus.GONE -> t.cmpGone
                        CompareStatus.BOTH -> null
                    },
                    r.band.label,
                    "${t.channelShort} ${r.channel}",
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            "${r.before?.let { u.signal(it) } ?: "–"} → ${r.after?.let { u.signal(it) } ?: "–"}",
            style = MaterialTheme.typography.titleSmall,
            color = cs.onSurfaceVariant,
            maxLines = 1,
        )
    }
}
