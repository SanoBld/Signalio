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
package app.signalio.ui.screens.speedtest

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.signalio.data.prefs.AppSettings
import app.signalio.data.speedtest.SpeedServers
import app.signalio.ui.components.ChoiceDialog

@Composable
fun SpeedServerPicker(settings: AppSettings, onDismiss: () -> Unit) {
    val selected by settings.speedServer.state.collectAsState()
    var customOpen by remember { mutableStateOf(false) }
    if (customOpen) {
        CustomServerDialog(settings) { customOpen = false; onDismiss() }
    } else {
        ChoiceDialog(
            title = "Test server",
            options = SpeedServers.all,
            label = { it.name + if (it.location.isNotBlank()) " - ${it.location}" else "" },
            selected = SpeedServers.all.firstOrNull { it.id == selected } ?: SpeedServers.default,
            onSelect = { if (it.id == "custom") customOpen = true else settings.speedServer.value = it.id },
            onDismiss = { if (!customOpen) onDismiss() },
        )
    }
}

@Composable
private fun CustomServerDialog(settings: AppSettings, onDismiss: () -> Unit) {
    var down by remember { mutableStateOf(settings.customDownloadUrl.value) }
    var up by remember { mutableStateOf(settings.customUploadUrl.value) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom server") },
        text = {
            Column {
                OutlinedTextField(
                    down, { down = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Download URL (a large file)") },
                )
                OutlinedTextField(
                    up, { up = it }, Modifier.fillMaxWidth().padding0(), singleLine = true,
                    label = { Text("Upload URL (optional)") },
                )
            }
        },
        confirmButton = {
            TextButton({
                settings.customDownloadUrl.value = down.trim()
                settings.customUploadUrl.value = up.trim()
                settings.speedServer.value = "custom"
                onDismiss()
            }, enabled = down.trim().startsWith("http")) { Text("Save") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}

private fun Modifier.padding0(): Modifier = this.then(Modifier.padding(top = 12.dp))
