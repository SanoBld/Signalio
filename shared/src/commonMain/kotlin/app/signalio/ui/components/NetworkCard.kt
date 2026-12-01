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

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.signalio.core.model.SignalStrength
import app.signalio.core.model.WifiNetwork
import app.signalio.core.util.Rssi
import app.signalio.core.util.signal
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_star
import app.signalio.shared.res.ic_star_outline
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.LocalUnits
import app.signalio.ui.theme.orSnap

fun shortStandard(s: String): String = s.substringAfter("(", s).removeSuffix(")")

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun NetworkCard(
    n: WifiNetwork,
    favorite: Boolean,
    connected: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    first: Boolean = true,
    last: Boolean = true,
    compact: Boolean = false,
    showVendor: Boolean = true,
) {
    val u = LocalUnits.current
    val t = LocalStrings.current
    val strength = Rssi.strength(n.rssi)
    val cs = MaterialTheme.colorScheme
    val progress by animateFloatAsState(
        Rssi.percent(n.rssi) / 100f,
        spring<Float>(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow).orSnap(),
        label = "rssi",
    )
    val badge =
        when (strength) {
            SignalStrength.FOUR, SignalStrength.THREE -> cs.primaryContainer
            SignalStrength.TWO -> cs.secondaryContainer
            SignalStrength.ONE -> cs.tertiaryContainer
            SignalStrength.ZERO -> cs.errorContainer
        }
    val onBadge =
        when (strength) {
            SignalStrength.FOUR, SignalStrength.THREE -> cs.onPrimaryContainer
            SignalStrength.TWO -> cs.onSecondaryContainer
            SignalStrength.ONE -> cs.onTertiaryContainer
            SignalStrength.ZERO -> cs.onErrorContainer
        }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().pressScale(source, 0.98f),
        interactionSource = source,
        shape = segmentedGroupShape(first, last, pressed),
        colors =
            CardDefaults.cardColors(
                containerColor = if (connected) cs.secondaryContainer else cs.surfaceContainerHigh,
            ),
    ) {
        Column(
            Modifier.padding(start = 16.dp, top = 14.dp, end = 6.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier.size(48.dp).clip(ExpressiveShapes.cookie9).background(badge),
                    contentAlignment = Alignment.Center,
                ) {
                    SIcon(signalIconFor(strength), tint = onBadge)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        n.ssid.ifBlank { t.hiddenNetwork },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${n.band.label} - ${t.channelShort} ${n.channel} - ${n.width.mhz} MHz",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    u.signal(n.rssi),
                    style = MaterialTheme.typography.titleSmall,
                    color =
                        if (strength ==
                            SignalStrength.ZERO
                        ) {
                            cs.error
                        } else {
                            cs.primary
                        },
                    maxLines = 1,
                )
                FavoriteToggle(favorite, onFavorite)
            }
            if (!compact) ProgressBar(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(end = 8.dp))
            if (!compact ||
                connected
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (connected) Pill(t.connectedPill, container = cs.primary, content = cs.onPrimary)
                    Pill(n.security.ifBlank { t.unknown })
                    if (!compact && n.standard.isNotBlank()) Pill(shortStandard(n.standard))
                    if (showVendor &&
                        !compact &&
                        n.vendor.isNotBlank()
                    ) {
                        Pill(n.vendor.take(28), container = cs.surfaceContainerHighest, content = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** Modern star toggle: filled tonal container when favourited. */
@Composable
fun FavoriteToggle(
    favorite: Boolean,
    onToggle: () -> Unit,
    size: androidx.compose.ui.unit.Dp = 24.dp,
) {
    val cs = MaterialTheme.colorScheme
    androidx.compose.material3.IconToggleButton(
        checked = favorite,
        onCheckedChange = { onToggle() },
        colors =
            androidx.compose.material3.IconButtonDefaults.iconToggleButtonColors(
                contentColor = cs.onSurfaceVariant,
                checkedContainerColor = cs.tertiaryContainer,
                checkedContentColor = cs.onTertiaryContainer,
            ),
    ) { SIcon(if (favorite) Res.drawable.ic_star else Res.drawable.ic_star_outline, size = size) }
}
