package io.github.smiley4.strategygame.lab.app.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.sp
import io.github.smiley4.strategygame.lab.app.Hex
import io.github.smiley4.strategygame.lab.app.toWorld
import kotlin.math.cos
import kotlin.math.sin

class RenderCtx(
    private val draw: DrawScope,
    private val camera: Camera,
    private val baseSize: Float,
    private val measurer: TextMeasurer,
) {

    val hexSize get() = baseSize * camera.zoom

    fun structured(block: StructuredRenderContext.() -> Unit) {
        StructuredRenderContext(this).apply(block).internalRender()
    }

    fun fillHex(h: Hex, color: Color, shrink: Float = 0.98f) =
        draw.drawPath(path(h, shrink), color)

    fun outlineHex(h: Hex, color: Color, width: Float = 1.5f, shrink: Float = 0.98f) =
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

    private fun center(h: Hex): Offset = h.toWorld(hexSize) + camera.offset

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
}
