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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File

@Composable
actual fun rememberShareActions(): ShareActions =
    remember {
        object : ShareActions {
            // Desktop has no share sheet: copy to the clipboard, then offer to save the content as a file.
            override fun shareText(
                title: String,
                text: String,
            ) {
                runCatching { Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null) }
                val isCsv = title.contains("CSV", ignoreCase = true)
                val base = title.replace(Regex("[^A-Za-z0-9_-]"), "_").trim('_').ifBlank { "signalio" }
                saveFile("$base" + if (isCsv) ".csv" else ".txt", if (isCsv) "text/csv" else "text/plain", text)
            }

            override fun pickImage(onResult: (Pair<String, ByteArray>?) -> Unit) {
                val dlg =
                    FileDialog(null as Frame?, "Signalio", FileDialog.LOAD).apply {
                        setFilenameFilter { _, n ->
                            n.lowercase().let {
                                it.endsWith(".png") ||
                                    it.endsWith(".jpg") ||
                                    it.endsWith(".jpeg")
                            }
                        }
                        isVisible = true
                    }
                val dir = dlg.directory
                val name = dlg.file
                onResult(
                    if (dir == null ||
                        name == null
                    ) {
                        null
                    } else {
                        runCatching { name to File(dir, name).readBytes() }.getOrNull()
                    },
                )
            }

            override fun pickFile(onResult: (String?) -> Unit) {
                val dlg = FileDialog(null as Frame?, "Signalio", FileDialog.LOAD).apply { isVisible = true }
                val dir = dlg.directory
                val name = dlg.file
                onResult(
                    if (dir == null ||
                        name == null
                    ) {
                        null
                    } else {
                        runCatching { File(dir, name).readText(Charsets.UTF_8) }.getOrNull()
                    },
                )
            }

            override fun saveFile(
                fileName: String,
                mime: String,
                content: String,
            ) {
                val dlg =
                    FileDialog(null as Frame?, fileName, FileDialog.SAVE).apply {
                        file = fileName
                        isVisible = true
                    }
                val dir = dlg.directory ?: return
                val name = dlg.file ?: return
                val data = if (mime == "text/csv" && !content.startsWith("\uFEFF")) "\uFEFF$content" else content
                runCatching { File(dir, name).writeText(data, Charsets.UTF_8) }
            }
        }
    }
