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

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_chevron_right
import app.signalio.shared.res.ic_expand_less
import app.signalio.shared.res.ic_expand_more
import app.signalio.ui.i18n.LocalStrings
import app.signalio.ui.theme.defaultEffects
import org.jetbrains.compose.resources.DrawableResource

class SettingRow(
    val title: String,
    val description: String? = null,
    val icon: DrawableResource? = null,
    val value: String? = null,
    val onClick: (() -> Unit)? = null,
    val trailing: (@Composable () -> Unit)? = null,
    val bottom: (@Composable () -> Unit)? = null,
    val dense: Boolean = false,
    val chevron: Boolean = false,
    /** Optional technical explanation, shown in a dialog behind a small "i" button. */
    val info: String? = null,
)

fun ColorScheme.settingsRowContainer(pressed: Boolean): Color =
    if (pressed) surfaceContainerHighest else surfaceContainerHigh

@Composable
fun SettingsGroup(
    title: String,
    items: List<SettingRow>,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        if (title.isNotBlank()) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, bottom = 6.dp),
            )
        }
        items.forEachIndexed { i, item -> SettingsRowView(item, i == 0, i == items.lastIndex) }
    }
}

@Composable
private fun SettingsRowView(
    item: SettingRow,
    first: Boolean,
    last: Boolean,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val shape = segmentedGroupShape(first, last, pressed)
    val bg by animateColorAsState(
        MaterialTheme.colorScheme.settingsRowContainer(pressed),
        animationSpec = defaultEffects(),
        label = "rowBg",
    )
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .pressScale(source, 0.985f)
            .clip(shape)
            .background(bg)
            .then(if (item.onClick != null) Modifier.clickable(source, ripple(), onClick = item.onClick) else Modifier),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(
                    min = if (item.dense) 56.dp else 72.dp,
                ).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.icon != null) {
                Box(
                    Modifier.size(44.dp).clip(ExpressiveShapes.cookie9).background(cs.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    SIcon(item.icon, tint = cs.onSecondaryContainer, size = 22.dp)
                }
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f)) {
                // The "i" button sits right after the title (not at the row end), so every value stays aligned on the right.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (item.info != null) {
                        Spacer(Modifier.width(2.dp))
                        InfoTip(title = item.title, body = item.info, buttonSize = 28.dp, iconSize = 18.dp)
                    }
                }
                if (item.description != null) {
                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                }
            }
            if (item.value != null) {
                Spacer(Modifier.width(12.dp))
                Text(
                    item.value,
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.primary,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(min = 56.dp, max = 200.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
            }
            if (item.trailing != null) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.heightIn(max = 48.dp), contentAlignment = Alignment.Center) { item.trailing.invoke() }
            }
            if (item.chevron) {
                Spacer(Modifier.width(8.dp))
                SIcon(Res.drawable.ic_chevron_right, tint = cs.onSurfaceVariant)
            }
        }
        if (item.bottom != null) {
            Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) { item.bottom.invoke() }
        }
    }
}

@Composable
fun <T> ChoiceDialog(
    title: String,
    options: List<T>,
    label: (T) -> String,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { o ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                onSelect(o)
                                onDismiss()
                            }.padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = o == selected, onClick = null)
                        Spacer(Modifier.width(14.dp))
                        Text(label(o), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { ExpressiveTextButton(onDismiss) { Text(LocalStrings.current.close) } },
    )
}

/** Settings-style group whose header toggles (arrow) between expanded and collapsed. */
@Composable
fun CollapsibleGroup(
    title: String,
    items: List<SettingRow>,
    modifier: Modifier = Modifier,
    startExpanded: Boolean = true,
) {
    var open by remember { mutableStateOf(startExpanded) }
    val cs = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable {
                    open = !open
                }.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = cs.primary, modifier = Modifier.weight(1f))
            SIcon(if (open) Res.drawable.ic_expand_less else Res.drawable.ic_expand_more, tint = cs.onSurfaceVariant)
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = open,
            enter =
                androidx.compose.animation.expandVertically(
                    androidx.compose.animation.core
                        .tween(260),
                ) +
                    androidx.compose.animation.fadeIn(
                        androidx.compose.animation.core
                            .tween(200),
                    ),
            exit =
                androidx.compose.animation.shrinkVertically(
                    androidx.compose.animation.core
                        .tween(220),
                ) +
                    androidx.compose.animation.fadeOut(
                        androidx.compose.animation.core
                            .tween(140),
                    ),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                items.forEachIndexed { i, item -> SettingsRowView(item, i == 0, i == items.lastIndex) }
            }
        }
    }
}
