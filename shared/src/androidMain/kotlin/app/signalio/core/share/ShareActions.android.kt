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
package app.signalio.core.share

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberShareActions(): ShareActions {
    val ctx = LocalContext.current
    val pending = remember { mutableStateOf("") }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
            if (uri != null) {
                runCatching {
                    ctx.contentResolver
                        .openOutputStream(
                            uri,
                        )?.use { it.write(pending.value.toByteArray(Charsets.UTF_8)) }
                }
            }
        }
    val onPicked = remember { mutableStateOf<(String?) -> Unit>({}) }
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val text =
                uri?.let {
                    runCatching {
                        ctx.contentResolver.openInputStream(it)?.use { s ->
                            s.readBytes().toString(Charsets.UTF_8)
                        }
                    }.getOrNull()
                }
            onPicked.value(text)
        }
    val onImage = remember { mutableStateOf<(Pair<String, ByteArray>?) -> Unit>({}) }
    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val res =
                uri?.let {
                    runCatching {
                        val bytes = ctx.contentResolver.openInputStream(it)?.use { s -> s.readBytes() }
                        val name = it.lastPathSegment?.substringAfterLast('/') ?: "plan"
                        bytes?.let { b -> name to b }
                    }.getOrNull()
                }
            onImage.value(res)
        }
    return remember(ctx, launcher, picker, imagePicker) {
        object : ShareActions {
            override fun shareText(
                title: String,
                text: String,
            ) {
                val send =
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, title)
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                ctx.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }

            override fun pickImage(onResult: (Pair<String, ByteArray>?) -> Unit) {
                onImage.value = onResult
                imagePicker.launch(arrayOf("image/png", "image/jpeg", "image/*"))
            }

            override fun pickFile(onResult: (String?) -> Unit) {
                onPicked.value = onResult
                picker.launch(arrayOf("application/json", "text/*", "*/*"))
            }

            override fun saveFile(
                fileName: String,
                mime: String,
                content: String,
            ) {
                // UTF-8 BOM so Excel opens accents in CSV correctly.
                pending.value = if (mime == "text/csv" && !content.startsWith("\uFEFF")) "\uFEFF$content" else content
                launcher.launch(fileName)
            }
        }
    }
}
