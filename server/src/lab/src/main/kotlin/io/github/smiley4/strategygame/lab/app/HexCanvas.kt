package io.github.smiley4.strategygame.lab.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.sp
import io.github.smiley4.strategygame.lab.app.Hex
import io.github.smiley4.strategygame.lab.app.toWorld
import io.github.smiley4.strategygame.lab.app.worldToHex
import kotlin.math.cos
import kotlin.math.sin

class Camera {
    var offset by mutableStateOf(Offset.Zero)   // screen position of hex (0,0) center
    var zoom by mutableStateOf(1f)
}

/** Drawing helpers handed to scenarios. All take hex coordinates, never pixels. */
class RenderCtx(
    private val draw: DrawScope,
    private val cam: Camera,
    private val baseSize: Float,
    private val measurer: TextMeasurer,
) {
    val hexSize get() = baseSize * cam.zoom
    fun center(h: Hex): Offset = h.toWorld(hexSize) + cam.offset

    private fun path(h: Hex, shrink: Float): Path {
        val c = center(h)
        return Path().apply {
            for (i in 0..5) {
                val a = Math.toRadians(60.0 * i - 30.0)
                val x = c.x + hexSize * shrink * cos(a).toFloat()
                val y = c.y + hexSize * shrink * sin(a).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
    }

    fun fillHex(h: Hex, color: Color, shrink: Float = 0.96f) =
        draw.drawPath(path(h, shrink), color)

    fun outlineHex(h: Hex, color: Color, width: Float = 1.5f, shrink: Float = 0.96f) =
        draw.drawPath(path(h, shrink), color, style = Stroke(width))

    fun circle(h: Hex, color: Color, radius: Float = 0.4f) =
        draw.drawCircle(color, hexSize * radius, center(h))

    fun line(a: Hex, b: Hex, color: Color, width: Float = 3f) =
        draw.drawLine(color, center(a), center(b), strokeWidth = width)

    /** Small centered label. [dy] shifts it in units of hex size (e.g. 0.5 = lower half). */
    fun text(h: Hex, str: String, color: Color = Color.Black, dy: Float = 0f, fontSize: Float = 12f) {
        if (hexSize < 14f) return                       // too small to read, skip
        val r = measurer.measure(str, TextStyle(fontSize = fontSize.sp))
        val c = center(h)
        draw.drawText(r, color, Offset(c.x - r.size.width / 2f, c.y - r.size.height / 2f + dy * hexSize))
    }
}

/**
 * Pan: drag (any button). Zoom: scroll wheel (around cursor).
 * Click: press+release without dragging. [onHexClick] gets (hex, isSecondaryButton).
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HexCanvas(
    modifier: Modifier = Modifier,
    baseSize: Float = 36f,
    onHover: (Hex?) -> Unit = {},
    onHexClick: (Hex, Boolean) -> Unit = { _, _ -> },
    render: RenderCtx.() -> Unit,
) {
    val cam = remember { Camera() }
    val measurer = rememberTextMeasurer()
    val hoverCb by rememberUpdatedState(onHover)
    val clickCb by rememberUpdatedState(onHexClick)
    var hover by remember { mutableStateOf<Hex?>(null) }
    var centered by remember { mutableStateOf(false) }

    fun hexAt(p: Offset) = worldToHex(p - cam.offset, baseSize * cam.zoom)

    Canvas(
        modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color(0xFFF4F4F4))
            .onSizeChanged {
                if (!centered && it.width > 0) {
                    cam.offset = Offset(it.width / 2f, it.height / 2f)
                    centered = true
                }
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var down: Offset? = null
                    var dragged = false
                    var button: PointerButton? = null
                    while (true) {
                        val ev = awaitPointerEvent()
                        val ch = ev.changes.first()
                        when (ev.type) {
                            PointerEventType.Scroll -> {
                                val f = if (ch.scrollDelta.y < 0) 1.1f else 1 / 1.1f
                                val z = (cam.zoom * f).coerceIn(0.2f, 6f)
                                val k = z / cam.zoom
                                cam.offset = ch.position - (ch.position - cam.offset) * k
                                cam.zoom = z
                            }
                            PointerEventType.Press -> {
                                down = ch.position; dragged = false; button = ev.button
                            }
                            PointerEventType.Move -> {
                                val d = down
                                if (d != null) {
                                    if ((ch.position - d).getDistance() > 6f) dragged = true
                                    if (dragged) cam.offset += ch.positionChange()
                                }
                                val h = hexAt(ch.position)
                                if (h != hover) { hover = h; hoverCb(h) }
                            }
                            PointerEventType.Release -> {
                                if (down != null && !dragged)
                                    clickCb(hexAt(ch.position), button == PointerButton.Secondary)
                                down = null
                            }
                            PointerEventType.Exit -> { hover = null; hoverCb(null) }
                            else -> {}
                        }
                    }
                }
            }
    ) {
        val ctx = RenderCtx(this, cam, baseSize, measurer)
        ctx.render()
        hover?.let { ctx.outlineHex(it, Color.Black, 3f, 1f) }
    }
}
