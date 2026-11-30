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
package app.signalio.ui.chrome

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.WindowState
import app.signalio.shared.res.Res
import app.signalio.shared.res.ic_network_wifi
import app.signalio.ui.components.SIcon
import java.awt.Cursor
import java.awt.Dimension
import java.awt.MouseInfo
import java.awt.Point
import java.awt.Rectangle
import java.awt.Toolkit
import java.awt.Window
import javax.swing.JWindow
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import javax.swing.Timer

private val MinWindow = Dimension(760, 560)
private val TitleBarHeight = 40.dp
private val EdgeThickness = 5.dp

/**
 * Custom chrome for the undecorated desktop window: a title bar painted with the app theme (so it follows
 * the accent color and light/dark mode), a drag area, window buttons and invisible resize edges.
 * Must be called inside the app theme.
 */
@Composable
fun WindowScope.DesktopWindowChrome(
    state: WindowState,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val awt = window
    var maximized by remember { mutableStateOf(false) }
    var restoreBounds by remember { mutableStateOf<Rectangle?>(null) }

    LaunchedEffect(awt) { awt.minimumSize = MinWindow }

    // Animate window bounds with an ease-out curve (~180 ms) instead of jumping.
    var anim by remember { mutableStateOf<Timer?>(null) }
    fun animateTo(target: Rectangle) {
        anim?.stop()
        val from = awt.bounds
        val start = System.nanoTime()
        val total = 180_000_000f
        val t = Timer(8, null)
        t.addActionListener {
            val k = ((System.nanoTime() - start) / total).coerceIn(0f, 1f)
            val e = 1f - (1f - k) * (1f - k) * (1f - k)
            fun lerp(a: Int, b: Int) = (a + (b - a) * e).toInt()
            awt.setBounds(lerp(from.x, target.x), lerp(from.y, target.y), lerp(from.width, target.width), lerp(from.height, target.height))
            if (k >= 1f) { awt.bounds = target; t.stop() }
        }
        anim = t
        t.start()
    }

    fun maximizedBounds(): Rectangle {
        // Usable screen area (excludes the taskbar / dock): native maximize of an undecorated window covers it.
        val gc = awt.graphicsConfiguration
        val b = gc.bounds
        val ins = Toolkit.getDefaultToolkit().getScreenInsets(gc)
        return Rectangle(b.x + ins.left, b.y + ins.top, b.width - ins.left - ins.right, b.height - ins.top - ins.bottom)
    }

    // True while the window is maximized or snapped to a screen half; dragging the title bar restores it.
    var snapped by remember { mutableStateOf(false) }

    // Translucent snap preview shown while dragging against a screen edge (Windows-style).
    val preview = remember {
        runCatching {
            JWindow().apply { focusableWindowState = false; type = java.awt.Window.Type.POPUP; runCatching { opacity = 0.28f } }
        }.getOrNull()
    }
    val previewColor = cs.primary
    LaunchedEffect(previewColor) { preview?.contentPane?.background = java.awt.Color(previewColor.red, previewColor.green, previewColor.blue) }
    DisposableEffect(Unit) { onDispose { preview?.dispose(); anim?.stop() } }

    fun fadeTo(target: Float, ms: Int = 140, then: () -> Unit = {}) {
        val from = runCatching { awt.opacity }.getOrDefault(1f)
        val start = System.nanoTime()
        val t = Timer(8, null)
        t.addActionListener {
            val k = ((System.nanoTime() - start) / (ms * 1_000_000f)).coerceIn(0f, 1f)
            runCatching { awt.opacity = (from + (target - from) * k).coerceIn(0f, 1f) }
            if (k >= 1f) { t.stop(); then() }
        }
        t.start()
    }

    // Fade-in on first show, and when coming back from the taskbar.
    LaunchedEffect(state.isMinimized) {
        if (!state.isMinimized) { runCatching { awt.opacity = 0f }; fadeTo(1f, 180) }
    }

    fun snapTarget(p: Point): Rectangle? {
        val u = maximizedBounds()
        val half = u.width / 2
        return when {
            p.y <= u.y + 1 -> u
            p.x <= u.x + 1 -> Rectangle(u.x, u.y, half, u.height)
            p.x >= u.x + u.width - 2 -> Rectangle(u.x + half, u.y, u.width - half, u.height)
            else -> null
        }
    }

    fun showPreview(r: Rectangle?) {
        val w = preview ?: return
        if (r == null) { if (w.isVisible) w.isVisible = false; return }
        w.bounds = Rectangle(r.x + 6, r.y + 6, r.width - 12, r.height - 12)
        if (!w.isVisible) w.isVisible = true
    }

    fun toggleMaximize() {
        if (snapped) {
            val r = restoreBounds ?: Rectangle(awt.x + 80, awt.y + 60, 1100, 780)
            snapped = false
            maximized = false
            animateTo(r)
        } else {
            restoreBounds = awt.bounds
            snapped = true
            maximized = true
            animateTo(maximizedBounds())
        }
    }

    // Drag started on a maximized/snapped window: restore its size under the cursor, like a native window.
    fun restoreForDrag(p: Point) {
        val r = restoreBounds ?: return
        val frac = ((p.x - awt.x).toFloat() / awt.width).coerceIn(0f, 1f)
        anim?.stop()
        awt.setBounds(p.x - (frac * r.width).toInt(), p.y - 20, r.width, r.height)
        snapped = false
        maximized = false
    }

    fun dropAt(p: Point) {
        showPreview(null)
        val target = snapTarget(p) ?: return
        restoreBounds = awt.bounds
        snapped = true
        maximized = target == maximizedBounds()
        animateTo(target)
    }

    // Rounded window corners (square when maximized/snapped); needs a transparent window.
    val radius by animateDpAsState(if (snapped) 0.dp else 14.dp, tween(160))
    val shape = RoundedCornerShape(radius)
    Box(
        Modifier.fillMaxSize().clip(shape).background(cs.surface)
            .then(if (snapped) Modifier else Modifier.border(1.dp, cs.outlineVariant, shape))
            .onPreviewKeyEvent { e ->
                // F11 / Alt+Enter toggle maximize.
                if (e.type == KeyEventType.KeyDown && (e.key == Key.F11 || (e.isAltPressed && e.key == Key.Enter))) { toggleMaximize(); true } else false
            },
    ) {
        Column(Modifier.fillMaxSize()) {
            TitleBar(
                maximized = maximized,
                onMinimize = { fadeTo(0f, 120) { state.isMinimized = true } },
                onToggleMaximize = ::toggleMaximize,
                onClose = { fadeTo(0f, 120) { onClose() } },
                onDragBegin = { p -> if (snapped) restoreForDrag(p) },
                onDragMove = { p -> showPreview(snapTarget(p)) },
                onDragEnd = { p -> dropAt(p) },
            )
            Box(Modifier.fillMaxWidth().weight(1f)) { content() }
        }
        if (!snapped) ResizeEdges(awt)
    }
}

@Composable
private fun WindowScope.TitleBar(
    maximized: Boolean,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
    onDragBegin: (Point) -> Unit,
    onDragMove: (Point) -> Unit,
    onDragEnd: (Point) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val win = window
    var dragStartPointer by remember { mutableStateOf<Point?>(null) }
    var dragStartLocation by remember { mutableStateOf<Point?>(null) }

    Row(
        Modifier.fillMaxWidth().height(TitleBarHeight).background(cs.surface),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.weight(1f).fillMaxHeight()
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { onToggleMaximize() })
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            val p = MouseInfo.getPointerInfo().location
                            onDragBegin(p)
                            dragStartPointer = p
                            dragStartLocation = win.location
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val sp = dragStartPointer ?: return@detectDragGestures
                            val sl = dragStartLocation ?: return@detectDragGestures
                            val p = MouseInfo.getPointerInfo().location
                            win.setLocation(sl.x + (p.x - sp.x), sl.y + (p.y - sp.y))
                            onDragMove(p)
                        },
                        onDragEnd = { onDragEnd(MouseInfo.getPointerInfo().location) },
                        onDragCancel = { onDragEnd(MouseInfo.getPointerInfo().location) },
                    )
                },
        ) {
            Row(
                Modifier.fillMaxSize().padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(cs.primaryContainer), contentAlignment = Alignment.Center) {
                    SIcon(Res.drawable.ic_network_wifi, tint = cs.onPrimaryContainer, size = 14.dp)
                }
                Text(
                    "Signalio",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        }
        val hover = cs.onSurface.copy(alpha = 0.08f)
        CaptionButton(onMinimize, hoverColor = hover, contentColor = cs.onSurface) { drawMinimize(it) }
        CaptionButton(onToggleMaximize, hoverColor = hover, contentColor = cs.onSurface) {
            if (maximized) drawRestore(it) else drawMaximize(it)
        }
        CaptionButton(onClose, hoverColor = cs.error, contentColor = cs.onSurface, hoverContentColor = cs.onError) { drawClose(it) }
    }
}

@Composable
private fun CaptionButton(
    onClick: () -> Unit,
    hoverColor: Color,
    contentColor: Color,
    hoverContentColor: Color = contentColor,
    glyph: DrawScope.(Color) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val tint by animateColorAsState(if (hovered) hoverContentColor else contentColor, tween(120))
    val bg by animateColorAsState(if (hovered) hoverColor else Color.Transparent, tween(120))
    Box(
        Modifier.width(46.dp).fillMaxHeight()
            .hoverable(source)
            .background(bg)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(10.dp)) { glyph(tint) }
    }
}

private fun DrawScope.drawMinimize(c: Color) =
    drawLine(c, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = 1.2.dp.toPx())

private fun DrawScope.drawMaximize(c: Color) =
    drawRect(c, topLeft = Offset(0.5f, 0.5f), size = Size(size.width - 1f, size.height - 1f), style = Stroke(1.2.dp.toPx()))

private fun DrawScope.drawRestore(c: Color) {
    val w = 1.2.dp.toPx()
    val o = size.width * 0.22f
    drawRect(c, topLeft = Offset(0.5f, o), size = Size(size.width - o - 1f, size.height - o - 1f), style = Stroke(w))
    drawLine(c, Offset(o, 0.5f), Offset(size.width - 0.5f, 0.5f), strokeWidth = w)
    drawLine(c, Offset(size.width - 0.5f, 0.5f), Offset(size.width - 0.5f, size.height - o), strokeWidth = w)
}

private fun DrawScope.drawClose(c: Color) {
    val w = 1.2.dp.toPx()
    drawLine(c, Offset(0f, 0f), Offset(size.width, size.height), strokeWidth = w)
    drawLine(c, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = w)
}

/** Invisible grips on the window border: an undecorated window has no native resize frame. */
@Composable
private fun ResizeEdges(win: Window) {
    val t = EdgeThickness
    val c = 14.dp
    Box(Modifier.fillMaxSize()) {
        Edge(Modifier.align(Alignment.TopStart).fillMaxWidth().height(t), Cursor.N_RESIZE_CURSOR, win, top = true)
        Edge(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(t), Cursor.S_RESIZE_CURSOR, win, bottom = true)
        Edge(Modifier.align(Alignment.TopStart).fillMaxHeight().width(t), Cursor.W_RESIZE_CURSOR, win, left = true)
        Edge(Modifier.align(Alignment.TopEnd).fillMaxHeight().width(t), Cursor.E_RESIZE_CURSOR, win, right = true)
        Edge(Modifier.align(Alignment.TopStart).size(c), Cursor.NW_RESIZE_CURSOR, win, top = true, left = true)
        Edge(Modifier.align(Alignment.TopEnd).size(c), Cursor.NE_RESIZE_CURSOR, win, top = true, right = true)
        Edge(Modifier.align(Alignment.BottomStart).size(c), Cursor.SW_RESIZE_CURSOR, win, bottom = true, left = true)
        Edge(Modifier.align(Alignment.BottomEnd).size(c), Cursor.SE_RESIZE_CURSOR, win, bottom = true, right = true)
    }
}

@Composable
private fun Edge(
    modifier: Modifier,
    cursor: Int,
    win: Window,
    left: Boolean = false,
    right: Boolean = false,
    top: Boolean = false,
    bottom: Boolean = false,
) {
    var startPointer by remember { mutableStateOf<Point?>(null) }
    var startBounds by remember { mutableStateOf<Rectangle?>(null) }
    Box(
        modifier.pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(cursor)))
            .pointerInput(left, right, top, bottom) {
                detectDragGestures(
                    onDragStart = {
                        startPointer = MouseInfo.getPointerInfo().location
                        startBounds = win.bounds
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val sp = startPointer ?: return@detectDragGestures
                        val sb = startBounds ?: return@detectDragGestures
                        // Screen coordinates keep the delta stable while the window itself moves.
                        val p = MouseInfo.getPointerInfo().location
                        val dx = p.x - sp.x
                        val dy = p.y - sp.y
                        var x = sb.x
                        var y = sb.y
                        var w = sb.width
                        var h = sb.height
                        if (right) w = (sb.width + dx).coerceAtLeast(MinWindow.width)
                        if (bottom) h = (sb.height + dy).coerceAtLeast(MinWindow.height)
                        if (left) {
                            w = (sb.width - dx).coerceAtLeast(MinWindow.width)
                            x = sb.x + sb.width - w
                        }
                        if (top) {
                            h = (sb.height - dy).coerceAtLeast(MinWindow.height)
                            y = sb.y + sb.height - h
                        }
                        win.setBounds(x, y, w, h)
                    },
                )
            },
    )
}
