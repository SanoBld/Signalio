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

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.signalio.core.model.SignalStrength
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_check
import app.signalio.shared.res.ic_expand_more
import app.signalio.shared.res.ic_lock
import app.signalio.shared.res.ic_lock_open
import app.signalio.shared.res.ic_signal_wifi_0_bar
import app.signalio.shared.res.ic_signal_wifi_1_bar
import app.signalio.shared.res.ic_signal_wifi_2_bar
import app.signalio.shared.res.ic_signal_wifi_3_bar
import app.signalio.shared.res.ic_signal_wifi_4_bar
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun SIcon(res: DrawableResource, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current, size: Dp = 24.dp) {
    Icon(painterResource(res), contentDescription = null, modifier = modifier.size(size), tint = tint)
}

fun signalIconFor(s: SignalStrength): DrawableResource = when (s) {
    SignalStrength.ZERO -> Res.drawable.ic_signal_wifi_0_bar
    SignalStrength.ONE -> Res.drawable.ic_signal_wifi_1_bar
    SignalStrength.TWO -> Res.drawable.ic_signal_wifi_2_bar
    SignalStrength.THREE -> Res.drawable.ic_signal_wifi_3_bar
    SignalStrength.FOUR -> Res.drawable.ic_signal_wifi_4_bar
}

fun lockIconFor(security: String): DrawableResource = if (security.equals("Open", true)) Res.drawable.ic_lock_open else Res.drawable.ic_lock
