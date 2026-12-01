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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.signalio.core.share.rememberShareActions
import app.signalio.core.util.formatClock
import app.signalio.core.util.isoUtc
import app.signalio.core.util.signal
import app.signalio.data.journal.ConnectionJournal
import app.signalio.data.journal.JournalEvent
import app.signalio.data.journal.JournalKind
import app.signalio.data.journal.journalCsv
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_download
import app.signalio.ui.components.ExpressiveOutlinedButton
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.SIcon
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalUnits
import app.signalio.ui.theme.signalColor
import org.koin.compose.koinInject

/** Connection events of the session, newest first: roaming, disconnections, channel changes, weak signal. */
@Composable
fun JournalScreen(modifier: Modifier = Modifier, journal: ConnectionJournal = koinInject()) {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val share = rememberShareActions()
    val events by journal.events.collectAsState()

    LazyColumn(
        modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item(key = "head") {
            Column(Modifier.padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(t.jrnIntro, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(t.jrnCount(events.size), style = MaterialTheme.typography.titleSmall, color = cs.onSurface, modifier = Modifier.weight(1f))
                    if (events.isNotEmpty()) {
                        ExpressiveOutlinedButton({ share.saveFile("signalio-connection-log.csv", "text/csv", journalCsv(events, ::isoUtc)) }) {
                            SIcon(Res.drawable.ic_download, size = 18.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(t.jrnExport)
                        }
                        ExpressiveTextButton({ journal.clear() }) { Text(t.jrnClear) }
                    }
                }
            }
        }
        if (events.isEmpty()) {
            item(key = "empty") { Text(t.jrnEmpty, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant) }
        }
        itemsIndexed(events, key = { i, e -> "${e.atMs}-${e.kind}-$i" }) { i, e ->
            EventRow(e, first = i == 0, last = i == events.lastIndex)
        }
    }
}

@Composable
private fun kindColor(k: JournalKind): Color = when (k) {
    JournalKind.CONNECTED, JournalKind.SIGNAL_OK -> signalColor(-45f)
    JournalKind.DISCONNECTED, JournalKind.SIGNAL_LOW -> signalColor(-95f)
    JournalKind.ROAMED, JournalKind.CHANNEL_CHANGED -> MaterialTheme.colorScheme.primary
}

@Composable
private fun EventRow(e: JournalEvent, first: Boolean, last: Boolean) {
    val t = LocalStrings.current
    val u = LocalUnits.current
    val cs = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Row(
        Modifier.fillMaxWidth().clip(if (first || last) shape else MaterialTheme.shapes.extraSmall)
            .background(cs.surfaceContainerLow).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(formatClock(e.atMs), style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        Box(Modifier.size(8.dp).clip(CircleShape).background(kindColor(e.kind)))
        Column(Modifier.weight(1f)) {
            Text(t.jrnEvent(e), style = MaterialTheme.typography.bodyMedium, color = cs.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val details = listOfNotNull(
                e.bssid.takeIf { it.isNotBlank() },
                e.rssi?.let { u.signal(it) },
                e.channel?.let { "ch $it" },
            ).joinToString(" · ")
            if (details.isNotBlank()) Text(details, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1)
        }
    }
}
