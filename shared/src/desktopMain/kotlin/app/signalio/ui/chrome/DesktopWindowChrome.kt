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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.WindowState
import app.signalio.core.model.ConnectionInfo
import app.signalio.core.util.signal
import app.signalio.data.repository.ScanRepository
import app.signalio.ui.theme.LocalUnits
import app.signalio.ui.theme.signalColor
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import java.awt.Cursor
import java.awt.Dimension
import java.awt.Frame
import java.awt.MouseInfo
import java.awt.Point
import java.awt.Rectangle
import java.awt.RenderingHints
import java.awt.Toolkit
import java.awt.Window
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.awt.event.WindowStateListener
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import javax.swing.JWindow
import javax.swing.SwingUtilities
import javax.swing.Timer

private val MinWindow = Dimension(760, 560)
private val TitleBarHeight = 40.dp
private val EdgeThickness = 5.dp
private val CornerRadiusFloating = 12.dp

/** How the window sits on the screen. Only a floating window can be resized from its borders. */
internal enum class WindowMode { Floating, Maximized, SnapLeft, SnapRight, Fullscreen }

/**
 * Custom chrome for the undecorated desktop window: a title bar painted with the app theme (it follows
 * the accent color and light/dark mode), window buttons placed the way the platform expects (left
 * "traffic lights" on macOS, right on Windows/Linux), snapping, a real fullscreen (F11) and resize
 * borders that only exist while the window floats. Must be called inside the app theme.
 */
@Composable
fun WindowScope.DesktopWindowChrome(
    state: WindowState,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val awt = window
    val isMac = remember { System.getProperty("os.name").orEmpty().lowercase().contains("mac") }

    var mode by remember { mutableStateOf(WindowMode.Floating) }
    // Bounds to come back to when leaving maximized / snapped / fullscreen.
    var floatingBounds by remember { mutableStateOf<Rectangle?>(null) }
    var beforeFullscreen by remember { mutableStateOf(WindowMode.Floating) }
    var active by remember { mutableStateOf(true) }

    // ---- window bounds animation (ease-out cubic, ~200 ms) ----
    var anim by remember { mutableStateOf<Timer?>(null) }
    fun animateTo(target: Rectangle) {
        anim?.stop()
        val from = awt.bounds
        val start = System.nanoTime()
        val total = 200_000_000f
        val t = Timer(8, null)
        t.addActionListener {
            val k = ((System.nanoTime() - start) / total).coerceIn(0f, 1f)
            val e = 1f - (1f - k) * (1f - k) * (1f - k)
            fun lerp(a: Int, b: Int) = (a + (b - a) * e).toInt()
            awt.setBounds(lerp(from.x, target.x), lerp(from.y, target.y), lerp(from.width, target.width), lerp(from.height, target.height))
            if (k >= 1f) {
                awt.bounds = target
                t.stop()
            }
        }
        anim = t
        t.start()
    }

    fun fadeTo(target: Float, ms: Int = 140, then: () -> Unit = {}) {
        val from = runCatching { awt.opacity }.getOrDefault(1f)
        val start = System.nanoTime()
        val t = Timer(8, null)
        t.addActionListener {
            val k = ((System.nanoTime() - start) / (ms * 1_000_000f)).coerceIn(0f, 1f)
            runCatching { awt.opacity = (from + (target - from) * k).coerceIn(0f, 1f) }
            if (k >= 1f) {
                t.stop()
                then()
            }
        }
        t.start()
    }

    /** Usable area of the current screen (without taskbar / dock / menu bar). */
    fun workArea(): Rectangle {
        val gc = awt.graphicsConfiguration
        val b = gc.bounds
        val ins = Toolkit.getDefaultToolkit().getScreenInsets(gc)
        return Rectangle(b.x + ins.left, b.y + ins.top, b.width - ins.left - ins.right, b.height - ins.top - ins.bottom)
    }

    fun boundsFor(m: WindowMode): Rectangle? {
        val u = workArea()
        val half = u.width / 2
        return when (m) {
            WindowMode.Floating -> null
            WindowMode.Maximized -> u
            WindowMode.SnapLeft -> Rectangle(u.x, u.y, half, u.height)
            WindowMode.SnapRight -> Rectangle(u.x + half, u.y, u.width - half, u.height)
            WindowMode.Fullscreen -> awt.graphicsConfiguration.bounds
        }
    }

    fun setMode(target: WindowMode) {
        if (target == mode) return
        if (mode == WindowMode.Floating) floatingBounds = awt.bounds
        mode = target
        val r = boundsFor(target) ?: floatingBounds ?: Rectangle(awt.x + 80, awt.y + 60, 1100, 780)
        animateTo(r)
    }

    fun toggleMaximize() = setMode(if (mode == WindowMode.Floating) WindowMode.Maximized else WindowMode.Floating)

    fun toggleFullscreen() {
        if (mode == WindowMode.Fullscreen) {
            setMode(beforeFullscreen)
        } else {
            beforeFullscreen = mode
            setMode(WindowMode.Fullscreen)
        }
    }

    // ---- listeners: focus (dims the title bar), OS-driven maximize, floating bounds memory ----
    val currentMode by rememberUpdatedState(mode)
    DisposableEffect(awt) {
        awt.minimumSize = MinWindow
        val focus = object : WindowAdapter() {
            override fun windowActivated(e: WindowEvent) { active = true }
            override fun windowDeactivated(e: WindowEvent) { active = false }
        }
        // Some systems maximize the frame themselves (Win+Up, window manager menus): turn that into
        // our own maximized mode so the borders, corners and restore size stay consistent.
        val osMaximize = WindowStateListener { e ->
            val frame = awt as? Frame ?: return@WindowStateListener
            if (e.newState and Frame.MAXIMIZED_BOTH == Frame.MAXIMIZED_BOTH) {
                SwingUtilities.invokeLater {
                    frame.extendedState = Frame.NORMAL
                    setMode(WindowMode.Maximized)
                }
            }
        }
        val moves = object : ComponentAdapter() {
            override fun componentResized(e: ComponentEvent) {
                // A floating window resized to cover the whole work area behaves as maximized.
                if (currentMode == WindowMode.Floating && anim?.isRunning != true && awt.bounds == workArea()) {
                    mode = WindowMode.Maximized
                }
            }
        }
        awt.addWindowListener(focus)
        awt.addWindowStateListener(osMaximize)
        awt.addComponentListener(moves)
        onDispose {
            awt.removeWindowListener(focus)
            awt.removeWindowStateListener(osMaximize)
            awt.removeComponentListener(moves)
            anim?.stop()
        }
    }

    // Fade in on first show and when coming back from the taskbar.
    LaunchedEffect(state.isMinimized) {
        if (!state.isMinimized) {
            runCatching { awt.opacity = 0f }
            fadeTo(1f, 180)
        }
    }

    // ---- snapping while dragging the title bar ----
    val preview = remember {
        runCatching {
            JWindow().apply {
                focusableWindowState = false
                type = Window.Type.POPUP
                runCatching { opacity = 0.25f }
            }
        }.getOrNull()
    }
    val previewColor = cs.primary
    LaunchedEffect(previewColor) { preview?.contentPane?.background = java.awt.Color(previewColor.red, previewColor.green, previewColor.blue) }
    DisposableEffect(Unit) { onDispose { preview?.dispose() } }

    fun snapTarget(p: Point): WindowMode? {
        val u = workArea()
        return when {
            p.y <= u.y + 1 -> WindowMode.Maximized
            p.x <= u.x + 1 -> WindowMode.SnapLeft
            p.x >= u.x + u.width - 2 -> WindowMode.SnapRight
            else -> null
        }
    }

    fun showPreview(m: WindowMode?) {
        val w = preview ?: return
        val r = m?.let(::boundsFor)
        if (r == null) {
            if (w.isVisible) w.isVisible = false
            return
        }
        w.bounds = Rectangle(r.x + 8, r.y + 8, r.width - 16, r.height - 16)
        if (!w.isVisible) w.isVisible = true
    }

    // Dragging a maximized / snapped window restores its floating size under the cursor, like a native window.
    fun restoreForDrag(p: Point) {
        if (mode == WindowMode.Floating) return
        val r = floatingBounds ?: Rectangle(0, 0, 1100, 780)
        val frac = ((p.x - awt.x).toFloat() / awt.width).coerceIn(0f, 1f)
        anim?.stop()
        mode = WindowMode.Floating
        awt.setBounds(p.x - (frac * r.width).toInt(), p.y - 18, r.width, r.height)
    }

    fun dropAt(p: Point) {
        showPreview(null)
        snapTarget(p)?.let(::setMode)
    }

    // ---- layout ----
    val floating = mode == WindowMode.Floating
    val fullscreen = mode == WindowMode.Fullscreen
    val radius by animateDpAsState(if (floating) CornerRadiusFloating else 0.dp, tween(180), label = "windowCorner")
    val shape = RoundedCornerShape(radius)
    val barHeight by animateDpAsState(if (fullscreen) 0.dp else TitleBarHeight, tween(220), label = "titleBarHeight")

    val bar: @Composable (Modifier) -> Unit = { m ->
        TitleBar(
            win = awt,
            modifier = m,
            isMac = isMac,
            active = active,
            mode = mode,
            onMinimize = { fadeTo(0f, 120) { state.isMinimized = true } },
            onToggleMaximize = ::toggleMaximize,
            onToggleFullscreen = ::toggleFullscreen,
            onClose = { fadeTo(0f, 120) { onClose() } },
            onDragBegin = ::restoreForDrag,
            onDragMove = { p -> showPreview(snapTarget(p)) },
            onDragEnd = ::dropAt,
        )
    }

    Box(
        Modifier.fillMaxSize().clip(shape).background(cs.surface)
            .then(if (floating) Modifier.border(1.dp, cs.outlineVariant, shape) else Modifier)
            .onPreviewKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when {
                    e.key == Key.F11 -> { toggleFullscreen(); true }
                    e.key == Key.Escape && fullscreen -> { toggleFullscreen(); true }
                    else -> false
                }
            },
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(barHeight).clipToBounds()) { bar(Modifier.height(TitleBarHeight)) }
            Box(Modifier.fillMaxWidth().weight(1f)) { content() }
        }
        if (fullscreen) FullscreenRevealBar(bar)
        if (floating) ResizeEdges(awt)
    }
}

/**
 * In fullscreen the title bar is hidden; touching the top edge of the screen slides it in over the
 * content, and it leaves again shortly after the pointer does.
 */
@Composable
private fun FullscreenRevealBar(bar: @Composable (Modifier) -> Unit) {
    val zone = remember { MutableInteractionSource() }
    val barSource = remember { MutableInteractionSource() }
    val zoneHovered by zone.collectIsHoveredAsState()
    val barHovered by barSource.collectIsHoveredAsState()
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(zoneHovered, barHovered) {
        if (zoneHovered || barHovered) {
            shown = true
        } else if (shown) {
            delay(450)
            shown = false
        }
    }
    Box(Modifier.fillMaxWidth().height(6.dp).hoverable(zone))
    AnimatedVisibility(
        visible = shown,
        enter = slideInVertically(tween(200)) { -it } + fadeIn(tween(200)),
        exit = slideOutVertically(tween(180)) { -it } + fadeOut(tween(180)),
    ) {
        bar(Modifier.height(TitleBarHeight).shadow(6.dp).hoverable(barSource))
    }
}

/** Title bar. [win] is the window it moves when dragged (null: no dragging, e.g. in previews). */
@Composable
internal fun TitleBar(
    win: Window?,
    modifier: Modifier,
    isMac: Boolean,
    active: Boolean,
    mode: WindowMode,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onClose: () -> Unit,
    onDragBegin: (Point) -> Unit,
    onDragMove: (Point) -> Unit,
    onDragEnd: (Point) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val fullscreen = mode == WindowMode.Fullscreen
    var dragStartPointer by remember { mutableStateOf<Point?>(null) }
    var dragStartLocation by remember { mutableStateOf<Point?>(null) }
    // An inactive window has a quieter title bar, as native ones do.
    val contentAlpha by animateFloatAsState(if (active) 1f else 0.55f, tween(160), label = "titleAlpha")

    Row(
        modifier.fillMaxWidth().background(if (fullscreen) cs.surfaceContainer else cs.surface),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isMac) {
            TrafficLights(active, mode, onClose, onMinimize, onToggleFullscreen, Modifier.padding(start = 14.dp, end = 6.dp))
        }
        Box(
            Modifier.weight(1f).fillMaxHeight()
                .pointerInput(isMac) { detectTapGestures(onDoubleTap = { onToggleMaximize() }) }
                .pointerInput(fullscreen, win) {
                    // No moving a fullscreen window: leave fullscreen first (F11 / Esc / button).
                    if (fullscreen || win == null) return@pointerInput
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
                Modifier.fillMaxSize().padding(start = if (isMac) 8.dp else 14.dp, end = 12.dp)
                    .graphicsLayer { alpha = contentAlpha },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppLogo(Modifier.size(18.dp))
                Text(
                    "Signalio",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.onSurface,
                    modifier = Modifier.padding(start = 9.dp),
                )
                ConnectionChip(Modifier.padding(start = 14.dp))
            }
        }
        if (!isMac) {
            Row(Modifier.fillMaxHeight().graphicsLayer { alpha = contentAlpha }) {
                val hover = cs.onSurface.copy(alpha = 0.08f)
                // The native set only (minimize, maximize / restore, close); fullscreen stays on F11.
                CaptionButton(onMinimize, hover, cs.onSurface) { c, _ -> drawMinimize(c) }
                CaptionButton(onToggleMaximize, hover, cs.onSurface, state = mode != WindowMode.Floating) { c, on ->
                    if (on) drawRestore(c) else drawMaximize(c)
                }
                CaptionButton(onClose, cs.error, cs.onSurface, hoverContentColor = cs.onError) { c, _ -> drawClose(c) }
            }
        }
    }
}

/** The colored app logo, decoded once at title-bar size (a full-size decode would waste megabytes). */
@Composable
private fun AppLogo(modifier: Modifier) {
    val bitmap: ImageBitmap? = remember {
        runCatching {
            val stream = Thread.currentThread().contextClassLoader?.getResourceAsStream("icons/signalio.png")
                ?: return@runCatching null
            val src = stream.use { ImageIO.read(it) } ?: return@runCatching null
            val size = 64
            val scaled = BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB)
            val g = scaled.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
            g.drawImage(src, 0, 0, size, size, null)
            g.dispose()
            scaled.toComposeImageBitmap()
        }.getOrNull()
    }
    if (bitmap != null) {
        Image(bitmap, contentDescription = null, modifier = modifier)
    } else {
        val c = MaterialTheme.colorScheme.primary
        Canvas(modifier) { drawCircle(c, radius = size.minDimension / 2.6f) }
    }
}

/** Live connection in the title bar: network name, signal bars and strength. Hidden when not connected. */
@Composable
private fun ConnectionChip(modifier: Modifier, repo: ScanRepository = koinInject()) {
    val cs = MaterialTheme.colorScheme
    val units = LocalUnits.current
    val snap by repo.latest.collectAsState()
    val conn: ConnectionInfo? = snap.connection?.takeIf { it.ssid.isNotBlank() }
    AnimatedVisibility(conn != null, modifier = modifier, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
        val c = conn ?: return@AnimatedVisibility
        Row(
            Modifier.clip(CircleShape).background(cs.surfaceContainerHigh).padding(horizontal = 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            val rssi = c.rssi
            val tint by animateColorAsState(if (rssi != null) signalColor(rssi.toFloat()) else cs.outline, tween(300), label = "chipTint")
            SignalBars(rssi, tint, Modifier.size(width = 14.dp, height = 11.dp))
            AnimatedContent(c.ssid, transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) }, label = "ssid") { ssid ->
                Text(
                    ssid,
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 220.dp),
                )
            }
            if (rssi != null) {
                Text(units.signal(rssi), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
        }
    }
}

/** Four rising bars, lit according to the signal strength. */
@Composable
private fun SignalBars(rssi: Int?, tint: Color, modifier: Modifier) {
    val off = MaterialTheme.colorScheme.outlineVariant
    val lit = when {
        rssi == null -> 0
        rssi >= -55 -> 4
        rssi >= -67 -> 3
        rssi >= -75 -> 2
        rssi >= -85 -> 1
        else -> 0
    }
    Canvas(modifier) {
        val gap = size.width * 0.12f
        val w = (size.width - gap * 3) / 4
        for (i in 0 until 4) {
            val h = size.height * (0.35f + 0.65f * (i + 1) / 4f)
            drawRoundRect(
                if (i < lit) tint else off,
                topLeft = Offset(i * (w + gap), size.height - h),
                size = Size(w, h),
                cornerRadius = CornerRadius(w / 3),
            )
        }
    }
}

/** macOS-style window buttons: close, minimize, fullscreen. Symbols show while the group is hovered. */
@Composable
private fun TrafficLights(
    active: Boolean,
    mode: WindowMode,
    onClose: () -> Unit,
    onMinimize: () -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier,
) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val idle = MaterialTheme.colorScheme.outlineVariant
    Row(modifier.hoverable(source), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Light(if (active || hovered) Color(0xFFFF5F57) else idle, hovered, onClose) { drawClose(it, inset = 0.28f) }
        Light(if (active || hovered) Color(0xFFFEBC2E) else idle, hovered, onMinimize) { drawMinimize(it) }
        Light(if (active || hovered) Color(0xFF28C840) else idle, hovered, onToggleFullscreen) { c ->
            if (mode == WindowMode.Fullscreen) drawExitFullscreen(c) else drawFullscreen(c)
        }
    }
}

@Composable
private fun Light(color: Color, showGlyph: Boolean, onClick: () -> Unit, glyph: DrawScope.(Color) -> Unit) {
    val fill by animateColorAsState(color, tween(150), label = "lightColor")
    val glyphAlpha by animateFloatAsState(if (showGlyph) 1f else 0f, tween(120), label = "lightGlyph")
    Box(
        Modifier.size(12.dp).clip(CircleShape).background(fill)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(6.dp).graphicsLayer { alpha = glyphAlpha }) { glyph(Color(0xB0000000)) }
    }
}

@Composable
private fun CaptionButton(
    onClick: () -> Unit,
    hoverColor: Color,
    contentColor: Color,
    hoverContentColor: Color = contentColor,
    state: Boolean = false,
    glyph: DrawScope.(Color, Boolean) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val tint by animateColorAsState(if (hovered) hoverContentColor else contentColor, tween(120), label = "captionTint")
    val bg by animateColorAsState(if (hovered) hoverColor else Color.Transparent, tween(120), label = "captionBg")
    Box(
        Modifier.width(46.dp).fillMaxHeight()
            .hoverable(source)
            .background(bg)
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center,
    ) {
        // Symbols with two states (maximize / restore, enter / exit fullscreen) cross-fade between them.
        Crossfade(state, animationSpec = tween(180), label = "captionGlyph") { s ->
            Canvas(Modifier.size(10.dp)) { glyph(tint, s) }
        }
    }
}

private fun DrawScope.stroke() = 1.2.dp.toPx()

private fun DrawScope.drawMinimize(c: Color) =
    drawLine(c, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = stroke())

private fun DrawScope.drawMaximize(c: Color) =
    drawRect(c, topLeft = Offset(0.5f, 0.5f), size = Size(size.width - 1f, size.height - 1f), style = Stroke(stroke()))

private fun DrawScope.drawRestore(c: Color) {
    val w = stroke()
    val o = size.width * 0.22f
    drawRect(c, topLeft = Offset(0.5f, o), size = Size(size.width - o - 1f, size.height - o - 1f), style = Stroke(w))
    drawLine(c, Offset(o, 0.5f), Offset(size.width - 0.5f, 0.5f), strokeWidth = w)
    drawLine(c, Offset(size.width - 0.5f, 0.5f), Offset(size.width - 0.5f, size.height - o), strokeWidth = w)
}

private fun DrawScope.drawClose(c: Color, inset: Float = 0f) {
    val i = size.width * inset / 2
    drawLine(c, Offset(i, i), Offset(size.width - i, size.height - i), strokeWidth = stroke())
    drawLine(c, Offset(size.width - i, i), Offset(i, size.height - i), strokeWidth = stroke())
}

/** Four corner brackets pointing outwards. */
private fun DrawScope.drawFullscreen(c: Color) {
    val w = stroke()
    val k = size.width * 0.34f
    val s = size.width
    drawLine(c, Offset(0f, k), Offset(0f, 0f), w); drawLine(c, Offset(0f, 0f), Offset(k, 0f), w)
    drawLine(c, Offset(s - k, 0f), Offset(s, 0f), w); drawLine(c, Offset(s, 0f), Offset(s, k), w)
    drawLine(c, Offset(0f, s - k), Offset(0f, s), w); drawLine(c, Offset(0f, s), Offset(k, s), w)
    drawLine(c, Offset(s - k, s), Offset(s, s), w); drawLine(c, Offset(s, s), Offset(s, s - k), w)
}

/** Four corner brackets pointing inwards. */
private fun DrawScope.drawExitFullscreen(c: Color) {
    val w = stroke()
    val k = size.width * 0.34f
    val s = size.width
    drawLine(c, Offset(k, 0f), Offset(k, k), w); drawLine(c, Offset(k, k), Offset(0f, k), w)
    drawLine(c, Offset(s - k, 0f), Offset(s - k, k), w); drawLine(c, Offset(s - k, k), Offset(s, k), w)
    drawLine(c, Offset(k, s), Offset(k, s - k), w); drawLine(c, Offset(k, s - k), Offset(0f, s - k), w)
    drawLine(c, Offset(s - k, s), Offset(s - k, s - k), w); drawLine(c, Offset(s - k, s - k), Offset(s, s - k), w)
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
