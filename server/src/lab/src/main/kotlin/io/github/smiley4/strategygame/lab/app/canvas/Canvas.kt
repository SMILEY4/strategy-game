package io.github.smiley4.strategygame.lab.app.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.rememberTextMeasurer
import io.github.smiley4.strategygame.lab.app.Hex
import io.github.smiley4.strategygame.lab.app.worldToHex


/**
 * Pan: drag (any button). Zoom: scroll wheel (around cursor).
 * Click: press+release without dragging. [onHexClick] gets (hex, isSecondaryButton).
 */
@Composable
@OptIn(ExperimentalComposeUiApi::class)
@Suppress("FunctionNaming", "LongMethod")
fun Canvas(
    modifier: Modifier = Modifier,
    baseSize: Float = 36f,
    onHover: (Hex?) -> Unit = {},
    onHexClick: (Hex, Boolean) -> Unit = { _, _ -> },
    render: RenderCtx.() -> Unit,
) {
    val camera = remember { Camera() }
    val measurer = rememberTextMeasurer()
    val hoverCb by rememberUpdatedState(onHover)
    val clickCb by rememberUpdatedState(onHexClick)
    var hover by remember { mutableStateOf<Hex?>(null) }
    var centered by remember { mutableStateOf(false) }

    fun hexAt(p: Offset): Hex {
        return worldToHex(p - camera.offset, baseSize * camera.zoom)
    }

    Canvas(
        modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color(0xFFF4F4F4))
            .onSizeChanged {
                if (!centered && it.width > 0) {
                    camera.offset = Offset(it.width / 2f, it.height / 2f)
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
                                val z = (camera.zoom * f).coerceIn(0.2f, 6f)
                                val k = z / camera.zoom
                                camera.offset = ch.position - (ch.position - camera.offset) * k
                                camera.zoom = z
                            }
                            PointerEventType.Press -> {
                                down = ch.position; dragged = false; button = ev.button
                            }
                            PointerEventType.Move -> {
                                val d = down
                                if (d != null) {
                                    if ((ch.position - d).getDistance() > 6f) dragged = true
                                    if (dragged) camera.offset += ch.positionChange()
                                }
                                val h = hexAt(ch.position)
                                if (h != hover) {
                                    hover = h; hoverCb(h)
                                }
                            }
                            PointerEventType.Release -> {
                                if (down != null && !dragged)
                                    clickCb(hexAt(ch.position), button == PointerButton.Secondary)
                                down = null
                            }
                            PointerEventType.Exit -> {
                                hover = null; hoverCb(null)
                            }
                            else -> {}
                        }
                    }
                }
            }
    ) {
        val ctx = RenderCtx(this, camera, baseSize, measurer)
        ctx.render()
        hover?.let { ctx.outlineHex(it, Color.Black, 3f, 1f) }
    }
}
