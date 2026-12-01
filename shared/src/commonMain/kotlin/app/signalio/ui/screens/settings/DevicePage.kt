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
package app.signalio.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.signalio.core.share.rememberShareActions
import app.signalio.core.util.PlatformKind
import app.signalio.core.util.currentPlatform
import app.signalio.data.device.AdapterType
import app.signalio.data.device.DeviceField
import app.signalio.data.device.DeviceInfo
import app.signalio.data.device.DeviceSectionKind
import app.signalio.data.device.NetworkAdapter
import app.signalio.data.device.collectDeviceInfo
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_devices
import app.signalio.shared.res.ic_info_outline
import app.signalio.shared.res.ic_network_wifi
import app.signalio.shared.res.ic_reset
import app.signalio.shared.res.ic_share
import app.signalio.ui.components.ExpressiveCard
import app.signalio.ui.components.ExpressiveShapes
import app.signalio.ui.components.ExpressiveTextButton
import app.signalio.ui.components.SIcon
import app.signalio.ui.components.SettingRow
import app.signalio.ui.components.SettingsGroup
import app.signalio.ui.i18n.LocalStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource

/** "My device": hardware, system and network adapters (Ethernet, Wi-Fi…). */
@Composable
internal fun DevicePage() {
    val t = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    var info by remember { mutableStateOf<DeviceInfo?>(null) }
    var reload by remember { mutableStateOf(0) }
    val share = rememberShareActions()
    var macInfo by remember { mutableStateOf(false) }
    if (macInfo) {
        AlertDialog(
            onDismissRequest = { macInfo = false },
            title = { Text(t.macInfoTitle) },
            text = { Text(t.macInfoBody) },
            confirmButton = { ExpressiveTextButton({ macInfo = false }) { Text(t.close) } },
        )
    }

    LaunchedEffect(reload) {
        info = null
        info = withContext(Dispatchers.Default) { collectDeviceInfo() }
    }

    val data = info
    if (data == null) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
            Text(
                t.deviceLoading,
                Modifier.padding(start = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
            )
        }
        return
    }
    if (data.sections.isEmpty() && data.adapters.isEmpty()) {
        Text(t.deviceUnavailable, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
        return
    }

    val sys =
        data.sections
            .firstOrNull { it.kind == DeviceSectionKind.SYSTEM }
            ?.items
            .orEmpty()
    val title =
        sys
            .firstOrNull {
                it.field == DeviceField.DEVICE ||
                    it.field == DeviceField.MODEL ||
                    it.field == DeviceField.HOSTNAME
            }?.value
            .orEmpty()
    val os = sys.firstOrNull { it.field == DeviceField.OS }?.value.orEmpty()
    ExpressiveCard(
        colors = CardDefaults.cardColors(containerColor = cs.primaryContainer, contentColor = cs.onPrimaryContainer),
    ) {
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier.size(56.dp).clip(ExpressiveShapes.cookie12).background(cs.primary),
                contentAlignment = Alignment.Center,
            ) {
                SIcon(Res.drawable.ic_devices, tint = cs.onPrimary, size = 28.dp)
            }
            Column(Modifier.weight(1f)) {
                Text(title.ifBlank { t.secDevice }, style = MaterialTheme.typography.titleLarge)
                if (os.isNotBlank()) Text(os, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveTextButton({ reload++ }) {
            SIcon(Res.drawable.ic_reset, size = 18.dp)
            Text(t.deviceRefresh, Modifier.padding(start = 8.dp))
        }
        ExpressiveTextButton({
            share.shareText(
                t.secDevice,
                data.toPlainText({
                    t.deviceSection(it.kind)
                }, {
                    (it.name ?: it.field?.let(t::deviceField).orEmpty())
                }, t::adapterType) { if (it) t.adapterConnected else t.adapterDisconnected },
            )
        }) {
            SIcon(Res.drawable.ic_share, size = 18.dp)
            Text(t.deviceShare, Modifier.padding(start = 8.dp))
        }
    }

    // Network adapters first: that is what matters most in a Wi-Fi analyzer.
    SettingsGroup(
        t.networkAdapters,
        if (data.adapters.isEmpty()) {
            listOf(SettingRow(t.noEthernet, icon = Res.drawable.ic_devices, dense = true))
        } else {
            data.adapters.map { adapterRow(it) { macInfo = true } } +
                if (data.adapters.none { it.type == AdapterType.ETHERNET }) {
                    listOf(SettingRow(t.noEthernet, icon = Res.drawable.ic_devices, dense = true))
                } else {
                    emptyList()
                }
        },
    )

    data.sections
        .filter { it.items.isNotEmpty() }
        .sortedBy {
            if (it.kind ==
                DeviceSectionKind.NETWORK
            ) {
                0
            } else {
                1
            }
        }.forEach { sec ->
            SettingsGroup(
                t.deviceSection(sec.kind),
                sec.items.map {
                    SettingRow(
                        it.name ?: it.field?.let(t::deviceField).orEmpty(),
                        t.deviceValue(it.value),
                        sectionIcon(sec.kind),
                    )
                },
            )
        }
}

private fun sectionIcon(k: DeviceSectionKind) =
    if (k ==
        DeviceSectionKind.NETWORK
    ) {
        Res.drawable.ic_network_wifi
    } else {
        Res.drawable.ic_devices
    }

@Composable
private fun adapterRow(
    a: NetworkAdapter,
    onMacInfo: () -> Unit,
): SettingRow {
    val t = LocalStrings.current
    val state = if (a.connected) t.adapterConnected else t.adapterDisconnected
    val lines =
        buildList {
            add("${t.adapterType(a.type)} · $state")
            if (a.description.isNotBlank() && a.description != a.name) add(a.description)
            if (a.speed.isNotBlank()) add(a.speed)
            if (a.mac.isNotBlank()) {
                add("MAC ${a.mac}")
            } else if (currentPlatform ==
                PlatformKind.ANDROID
            ) {
                add(t.macUnavailable)
            }
            if (a.addresses.isNotEmpty()) add(a.addresses.joinToString("  ·  "))
            if (a.driver.isNotBlank()) add("${t.deviceField(DeviceField.DRIVER)} ${a.driver}")
            addAll(a.extra)
        }
    return SettingRow(
        title = a.name,
        description = lines.joinToString("\n").ifBlank { null },
        icon = if (a.type == AdapterType.WIFI) Res.drawable.ic_network_wifi else Res.drawable.ic_devices,
        trailing =
            if (a.mac.isBlank() && currentPlatform == PlatformKind.ANDROID) {
                (
                    {
                        IconButton(onMacInfo, Modifier.size(40.dp)) {
                            Icon(
                                painterResource(Res.drawable.ic_info_outline),
                                contentDescription = t.macInfoTitle,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                )
            } else {
                null
            },
    )
}
