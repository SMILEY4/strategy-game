package io.github.smiley4.strategygame.lab.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import io.github.composefluent.component.Slider

@Composable
@Suppress("FunctionNaming", "LongParameterList")
fun LabSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    label: String? = null,
    valueText: String = value.toString(),
) {
    LabColumn(modifier) {
        if (label != null) {
            LabRow(Modifier.fillMaxWidth()) {
                LabText(label)
                LabText(valueText, modifier = Modifier.weight(1f))
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(32.dp),
            valueRange = valueRange,
            steps = steps,
            showTickMark = steps > 0,
        )
    }
}
