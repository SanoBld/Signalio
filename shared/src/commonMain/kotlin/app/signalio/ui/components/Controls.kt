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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_check
import app.signalio.shared.res.ic_close
import app.signalio.shared.res.ic_search
import app.signalio.shared.res.ic_share
import app.signalio.shared.res.ic_sort
import app.signalio.ui.theme.defaultEffects
import org.jetbrains.compose.resources.DrawableResource

class MenuAction(
    val label: String,
    val icon: DrawableResource? = null,
    val selected: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
fun MenuIconButton(
    icon: DrawableResource,
    actions: List<MenuAction>,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        IconButton({ open = true }) { SIcon(icon) }
        DropdownMenu(open, { open = false }) {
            actions.forEach { a ->
                DropdownMenuItem(
                    text = { Text(a.label) },
                    leadingIcon = a.icon?.let { ic -> { SIcon(ic) } },
                    trailingIcon =
                        if (a.selected) {
                            (
                                {
                                    SIcon(
                                        Res.drawable.ic_check,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            )
                        } else {
                            null
                        },
                    onClick = {
                        open = false
                        a.onClick()
                    },
                )
            }
        }
    }
}

@Composable
fun ShareMenuButton(
    actions: List<MenuAction>,
    modifier: Modifier = Modifier,
) = MenuIconButton(Res.drawable.ic_share, actions, modifier)

@Composable
fun SortMenuButton(
    actions: List<MenuAction>,
    modifier: Modifier = Modifier,
) = MenuIconButton(Res.drawable.ic_sort, actions, modifier)

/** Rounded Material You search field. */
@Composable
fun SearchField(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    TextField(
        value,
        onChange,
        modifier = modifier.fillMaxWidth().height(56.dp),
        singleLine = true,
        placeholder = { Text(hint) },
        leadingIcon = { SIcon(Res.drawable.ic_search) },
        trailingIcon =
            if (value.isNotEmpty()) {
                (
                    {
                        IconButton({ onChange("") }) { SIcon(Res.drawable.ic_close) }
                    }
                )
            } else {
                null
            },
        shape = CircleShape,
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = cs.surfaceContainerHigh,
                unfocusedContainerColor = cs.surfaceContainerHigh,
                focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
            ),
    )
}

/** Pill shaped single-choice selector (Material You look). */
@Composable
fun <T> PillSegmented(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    icon: ((T) -> DrawableResource)? = null,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(cs.surfaceContainerHigh)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { o ->
            val on = o == selected
            val bg by animateColorAsState(
                if (on) cs.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent,
                defaultEffects(),
                label = "seg",
            )
            Row(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable { onSelect(o) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon !=
                    null
                ) {
                    SIcon(icon(o), size = 18.dp, tint = if (on) cs.onSecondaryContainer else cs.onSurfaceVariant)
                    Box(Modifier.size(6.dp))
                }
                Text(
                    label(o),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (on) cs.onSecondaryContainer else cs.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
