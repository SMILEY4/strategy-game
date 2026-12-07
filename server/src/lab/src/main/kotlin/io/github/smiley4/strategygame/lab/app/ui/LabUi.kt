package io.github.smiley4.strategygame.lab.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private object LabDropdownPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = anchorBounds.left.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val below = anchorBounds.bottom
        val above = anchorBounds.top - popupContentSize.height
        val y = if (below + popupContentSize.height <= windowSize.height) below else above.coerceAtLeast(0)
        return IntOffset(x, y)
    }
}

@Composable
fun LabButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val palette = LabTheme.palette
    val metrics = LabTheme.metrics
    val fill = if (enabled) palette.surface else palette.disabled
    val textColor = if (enabled) palette.text else palette.mutedText
    Box(
        modifier = modifier
            .height(metrics.controlHeight)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(metrics.cornerRadius))
            .background(fill)
            .border(1.dp, palette.borderStrong, androidx.compose.foundation.shape.RoundedCornerShape(metrics.cornerRadius))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = metrics.controlPadding),
        contentAlignment = Alignment.Center,
    ) {
        LabText(text, color = textColor, maxLines = 1)
    }
}

@Composable
fun <T> LabSelect(
    value: T,
    options: List<T>,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: ((T) -> String) = { it.toString() },
) {
    var expanded by remember { mutableStateOf(false) }
    var anchorWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current
    Box(modifier.onGloballyPositioned { anchorWidth = it.size.width }) {
        LabButton(
            text = "${label(value)}  ▾",
            modifier = Modifier.fillMaxWidth(),
            onClick = { expanded = !expanded },
        )
        if (expanded) {
            Popup(
                popupPositionProvider = LabDropdownPositionProvider,
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    modifier = Modifier
                        .then(
                            if (anchorWidth > 0) {
                                Modifier.width(with(density) { anchorWidth.toDp() })
                            } else {
                                Modifier.widthIn(min = 150.dp)
                            },
                        )
                        .shadow(4.dp)
                        .background(LabTheme.palette.surfaceRaised)
                        .border(1.dp, LabTheme.palette.border),
                ) {
                    options.forEach { option ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelected(option)
                                    expanded = false
                                }
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                        ) {
                            LabText(label(option), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LabSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    label: String? = null,
    valueText: String = value.toString(),
) {
    val palette = LabTheme.palette
    val updateAt = { x: Float, width: Float ->
        if (width > 0) {
            val fraction = (x / width).coerceIn(0f, 1f)
            val raw = valueRange.start + fraction * (valueRange.endInclusive - valueRange.start)
            val stepped = if (steps > 0) {
                val count = steps + 1
                (valueRange.start + ((raw - valueRange.start) / (valueRange.endInclusive - valueRange.start) * count).roundToInt() *
                    (valueRange.endInclusive - valueRange.start) / count)
            } else {
                raw
            }
            onValueChange(stepped.coerceIn(valueRange))
        }
    }

    Column(modifier) {
        if (label != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LabText(label)
                LabText(valueText, color = palette.accent)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .pointerInput(valueRange, steps) {
                    detectTapGestures { updateAt(it.x, size.width.toFloat()) }
                }
                .pointerInput(valueRange, steps) {
                    detectDragGestures(
                        onDragStart = { updateAt(it.x, size.width.toFloat()) },
                        onDrag = { change, _ ->
                            updateAt(change.position.x, size.width.toFloat())
                        },
                    )
                },
        ) {
            Canvas(Modifier.fillMaxWidth().height(22.dp)) {
                val centerY = size.height / 2
                val startX = 4.dp.toPx()
                val endX = size.width - 4.dp.toPx()
                val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
                val thumbX = startX + (endX - startX) * fraction
                drawLine(palette.border, Offset(startX, centerY), Offset(endX, centerY), 3.dp.toPx())
                drawLine(palette.accent, Offset(startX, centerY), Offset(thumbX, centerY), 3.dp.toPx())
                drawCircle(palette.surfaceRaised, 6.dp.toPx(), Offset(thumbX, centerY))
                drawCircle(palette.accent, 6.dp.toPx(), Offset(thumbX, centerY), style = Stroke(1.5.dp.toPx()))
            }
        }
    }
}

@Composable
fun LabCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .background(
                    if (checked) LabTheme.palette.accent else LabTheme.palette.surface,
                    androidx.compose.foundation.shape.RoundedCornerShape(2.dp),
                )
                .border(1.dp, LabTheme.palette.borderStrong, androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                .toggleable(checked, role = Role.Checkbox, onValueChange = onCheckedChange),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) LabText("✓", color = LabTheme.palette.accentText, style = LabTheme.body.copy(fontSize = 10.sp))
        }
        LabText(text)
    }
}

@Composable
fun LabText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LabTheme.palette.text,
    style: TextStyle = LabTheme.body,
    maxLines: Int = Int.MAX_VALUE,
) {
    BasicText(text, modifier = modifier, style = style.copy(color = color), maxLines = maxLines)
}

@Composable
fun LabColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LabTheme.metrics.gap), content = content)
}

@Composable
fun LabRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LabTheme.metrics.gap),
        content = content,
    )
}

@Composable
fun LabSeparator() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LabTheme.palette.border))
}
