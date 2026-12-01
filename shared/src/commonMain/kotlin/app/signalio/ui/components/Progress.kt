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

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.ui.theme.LocalReduceMotion

/**
 * Determinate bar: wavy normally, flat when motion is reduced. The wave travels slowly:
 * the travelling wave is kept slow; reduce-motion switches to the flat bar.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    if (LocalReduceMotion.current) {
        LinearProgressIndicator(progress = progress, modifier = modifier)
    } else {
        LinearWavyProgressIndicator(progress = progress, modifier = modifier, waveSpeed = 8.dp)
    }
}

/** Indeterminate activity bar; a static partial bar when motion is reduced. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ActivityBar(modifier: Modifier = Modifier) {
    if (LocalReduceMotion.current) {
        LinearProgressIndicator(progress = { 0.4f }, modifier = modifier)
    } else {
        LinearWavyProgressIndicator(modifier = modifier)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingSpinner(modifier: Modifier = Modifier) {
    if (LocalReduceMotion.current) CircularProgressIndicator(modifier) else ContainedLoadingIndicator(modifier)
}
