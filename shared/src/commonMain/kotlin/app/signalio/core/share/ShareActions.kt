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

/** Platform sharing: system share sheet / clipboard, and saving text content to a user-chosen file. */
interface ShareActions {
    fun shareText(title: String, text: String)
    fun saveFile(fileName: String, mime: String, content: String)

    /** Lets the user choose a text file; [onResult] receives its content (null if cancelled or unreadable). */
    fun pickFile(onResult: (String?) -> Unit)
<<<<<<< HEAD

    /** Lets the user choose an image (floor plan). [onResult] gets (file name, bytes), or null if cancelled. */
    fun pickImage(onResult: (Pair<String, ByteArray>?) -> Unit)
=======
>>>>>>> 4f3dc5619da3ddf05f1d323d222f3533bac49126
}

@Composable
expect fun rememberShareActions(): ShareActions
