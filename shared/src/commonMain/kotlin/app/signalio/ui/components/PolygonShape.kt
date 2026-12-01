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

import androidx.compose.material3.MaterialShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.graphics.shapes.RoundedPolygon

private fun RoundedPolygon.toComposePath(): Path {
    val path = Path()
    val cubics = cubics
    if (cubics.isEmpty()) return path
    path.moveTo(cubics.first().anchor0X, cubics.first().anchor0Y)
    for (c in cubics) {
        path.cubicTo(c.control0X, c.control0Y, c.control1X, c.control1Y, c.anchor1X, c.anchor1Y)
    }
    path.close()
    return path
}

/** Compose [Shape] drawing a Material 3 Expressive polygon (cookie, burst, clover...) fitted to the component bounds. */
class PolygonShape(
    private val polygon: RoundedPolygon,
    private val startAngle: Int = 0,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        // A fresh path per call: the polygon helper must not share mutable paths between layers.
        val path = polygon.toComposePath()
        val b = path.getBounds()
        if (b.width > 0f && b.height > 0f && size.width > 0f && size.height > 0f) {
            val k = minOf(size.width / b.width, size.height / b.height)
            val m = Matrix()
            m.translate(size.width / 2f, size.height / 2f)
            m.scale(k, k)
            m.translate(-b.center.x, -b.center.y)
            path.transform(m)
        }
        return Outline.Generic(path)
    }
}

/** The expressive shape set used across the app. */
object ExpressiveShapes {
    val cookie9: Shape @Composable get() = remember { PolygonShape(MaterialShapes.Cookie9Sided) }
    val cookie6: Shape @Composable get() = remember { PolygonShape(MaterialShapes.Cookie6Sided) }
    val cookie12: Shape @Composable get() = remember { PolygonShape(MaterialShapes.Cookie12Sided) }
    val burst: Shape @Composable get() = remember { PolygonShape(MaterialShapes.SoftBurst) }
    val sunny: Shape @Composable get() = remember { PolygonShape(MaterialShapes.Sunny) }
    val clover: Shape @Composable get() = remember { PolygonShape(MaterialShapes.Clover8Leaf) }
}
