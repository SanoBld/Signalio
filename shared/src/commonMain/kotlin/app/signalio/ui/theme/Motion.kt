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
package app.signalio.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** True when the user asked to reduce motion: every decorative animation is skipped. */
val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun <T> FiniteAnimationSpec<T>.orSnap(): FiniteAnimationSpec<T> = if (LocalReduceMotion.current) snap() else this

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> fastSpatial(): FiniteAnimationSpec<T> =
    if (LocalReduceMotion.current) snap() else MaterialTheme.motionScheme.fastSpatialSpec()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> defaultSpatial(): FiniteAnimationSpec<T> =
    if (LocalReduceMotion.current) snap() else MaterialTheme.motionScheme.defaultSpatialSpec()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> defaultEffects(): FiniteAnimationSpec<T> =
    if (LocalReduceMotion.current) snap() else MaterialTheme.motionScheme.defaultEffectsSpec()
