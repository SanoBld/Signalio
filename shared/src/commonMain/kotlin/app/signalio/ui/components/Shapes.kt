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

import app.signalio.ui.theme.fastSpatial
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Connected list shape: large outer corners, small inner corners, relaxes when pressed (Metrolist style). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun segmentedGroupShape(isFirst: Boolean, isLast: Boolean, pressed: Boolean, outer: Dp = 20.dp, inner: Dp = 5.dp): Shape {
    val spec = fastSpatial<Dp>()
    val top by animateDpAsState(if (isFirst || pressed) outer else inner, spec, label = "segTop")
    val bottom by animateDpAsState(if (isLast || pressed) outer else inner, spec, label = "segBottom")
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
