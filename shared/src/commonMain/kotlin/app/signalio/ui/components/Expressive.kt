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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_check
import app.signalio.ui.theme.LocalReduceMotion
import app.signalio.ui.theme.fastSpatial
import org.jetbrains.compose.resources.DrawableResource

/** Springy "squish" while a component is pressed (Material 3 Expressive feel). */
fun Modifier.pressScale(
    source: InteractionSource,
    pressedScale: Float = 0.96f,
): Modifier =
    composed {
        val pressed by source.collectIsPressedAsState()
        val reduce = LocalReduceMotion.current
        val scale by animateFloatAsState(
            if (pressed && !reduce) pressedScale else 1f,
            fastSpatial(),
            label = "pressScale",
        )
        graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    }

/**
 * Card whose corners and size react to presses. Static (non clickable) when [onClick] is null.
 */
@Composable
fun ExpressiveCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    restingCorner: Dp = 28.dp,
    pressedCorner: Dp = 14.dp,
    colors: CardColors = CardDefaults.cardColors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (onClick == null) {
        Card(
            modifier.animateContentSize(),
            shape = RoundedCornerShape(restingCorner),
            colors = colors,
            content = content,
        )
        return
    }
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val corner by animateDpAsState(
        if (pressed) pressedCorner else restingCorner,
        fastSpatial(),
        label = "cardCorner",
    )
    Card(
        onClick = onClick,
        modifier = modifier.pressScale(source, 0.975f).animateContentSize(),
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        colors = colors,
        interactionSource = source,
        content = content,
    )
}

/** Filter/selection chip rendered as an expressive toggle button (shape morphs when pressed and checked). */
@Composable
fun ExpressiveChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = modifier.height(ButtonDefaults.ExtraSmallContainerHeight).semantics { role = Role.Checkbox },
        enabled = enabled,
        shapes = ToggleButtonDefaults.shapesFor(ButtonDefaults.ExtraSmallContainerHeight),
        colors =
            ToggleButtonDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        contentPadding = ButtonDefaults.ExtraSmallContentPadding,
    ) {
        leading?.let {
            it()
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * Connected single-choice button group (the segmented selector, Metrolist style): buttons touch each other,
 * the pressed one squishes and the selected one becomes fully rounded.
 */
@Composable
fun <T> ExpressiveButtonGroup(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    icon: ((T) -> DrawableResource?)? = null,
    /** Small screens: buttons keep their natural width in a row that scrolls sideways. */
    scrollable: Boolean = false,
) {
    Row(
        if (scrollable) modifier.horizontalScroll(rememberScrollState()) else modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { i, o ->
            val isSelected = o == selected
            val shapes =
                when {
                    options.size == 1 -> ToggleButtonDefaults.shapesFor(ButtonDefaults.ExtraSmallContainerHeight)
                    i == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    i == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
            ToggleButton(
                checked = isSelected,
                onCheckedChange = { onSelect(o) },
                modifier = (if (scrollable) Modifier else Modifier.weight(1f)).semantics { role = Role.RadioButton },
                shapes = shapes,
                contentPadding = ButtonDefaults.ExtraSmallContentPadding,
            ) {
                AnimatedVisibility(
                    visible = isSelected,
                    enter = if (LocalReduceMotion.current) EnterTransition.None else expandHorizontally() + fadeIn(),
                    exit = if (LocalReduceMotion.current) ExitTransition.None else shrinkHorizontally() + fadeOut(),
                ) {
                    SIcon(Res.drawable.ic_check, size = 18.dp)
                }
                if (isSelected) Spacer(Modifier.width(6.dp))
                val ic = icon?.invoke(o)
                if (ic != null && !isSelected) {
                    SIcon(ic, size = 18.dp)
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    label(o),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) = androidx.compose.material3.Button(
    onClick = onClick,
    shapes = ButtonDefaults.shapes(),
    modifier = modifier,
    enabled = enabled,
    content = content,
)

@Composable
fun ExpressiveTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) = FilledTonalButton(
    onClick = onClick,
    shapes = ButtonDefaults.shapes(),
    modifier = modifier,
    enabled = enabled,
    content = content,
)

@Composable
fun ExpressiveOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) = OutlinedButton(
    onClick = onClick,
    shapes = ButtonDefaults.shapes(),
    modifier = modifier,
    enabled = enabled,
    content = content,
)

@Composable
fun ExpressiveTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) = androidx.compose.material3.TextButton(
    onClick = onClick,
    shapes = ButtonDefaults.shapes(),
    modifier = modifier,
    enabled = enabled,
    content = content,
)
