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
package app.signalio.core.export

private fun ascii(s: String): String {
    val map =
        mapOf(
            'é' to 'e',
            'è' to 'e',
            'ê' to 'e',
            'ë' to 'e',
            'à' to 'a',
            'â' to 'a',
            'ä' to 'a',
            'î' to 'i',
            'ï' to 'i',
            'ô' to 'o',
            'ö' to 'o',
            'ù' to 'u',
            'û' to 'u',
            'ü' to 'u',
            'ç' to 'c',
            'É' to 'E',
            'È' to 'E',
            'À' to 'A',
            'Ç' to 'C',
            '\u2265' to '>',
            '\u00b7' to '-',
            '\u2013' to '-',
            '\u2014' to '-',
            '\u2026' to '.',
            '\u00e6' to 'a',
            '\u0153' to 'o',
            'Ê' to 'E',
            'Ô' to 'O',
            'Î' to 'I',
            'Ù' to 'U',
            'Â' to 'A',
            '\u2264' to '<',
            '\u00a0' to ' ',
            '\u2019' to '\'',
        )
    return buildString {
        for (c in s) {
            val m = map[c] ?: c
            append(if (m.code in 32..126) m else '?')
        }
    }.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
}

/** Minimal dependency-free PDF writer: monospaced text on A4 pages. Output is pure ASCII so it can be saved as text bytes. */
fun buildPdf(lines: List<String>): String {
    val perPage = 56
    val width = 94
    // Wrap instead of truncating so no value is ever cut off.
    val wrapped =
        lines.flatMap { l ->
            if (l.length <=
                width
            ) {
                listOf(l)
            } else {
                listOf(l.take(width)) + l.drop(width).chunked(width - 4).map { "    $it" }
            }
        }
    val pages = wrapped.chunked(perPage).ifEmpty { listOf(listOf("")) }
    val sb = StringBuilder("%PDF-1.4\n")
    val offs = mutableListOf<Int>()

    fun obj(body: String) {
        offs += sb.length
        sb.append("${offs.size} 0 obj\n$body\nendobj\n")
    }
    obj("<< /Type /Catalog /Pages 2 0 R >>")
    obj(
        "<< /Type /Pages /Count ${pages.size} /Kids [" + pages.indices.joinToString(" ") { "${4 + 2 * it} 0 R" } +
            "] >>",
    )
    obj("<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>")
    pages.forEachIndexed { i, pg ->
        obj(
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents ${5 + 2 * i} 0 R >>",
        )
        val stream =
            buildString {
                append("BT /F1 8.5 Tf 12 TL 40 800 Td\n")
                pg.forEach { append("(").append(ascii(it)).append(") Tj T*\n") }
                append("ET\nBT /F1 8 Tf 40 28 Td (Signalio - page ${i + 1}/${pages.size}) Tj ET")
            }
        obj("<< /Length ${stream.length} >>\nstream\n$stream\nendstream")
    }
    val xref = sb.length
    sb.append("xref\n0 ${offs.size + 1}\n0000000000 65535 f \n")
    offs.forEach { sb.append(it.toString().padStart(10, '0')).append(" 00000 n \n") }
    sb.append("trailer\n<< /Size ${offs.size + 1} /Root 1 0 R >>\nstartxref\n$xref\n%%EOF\n")
    return sb.toString()
}
