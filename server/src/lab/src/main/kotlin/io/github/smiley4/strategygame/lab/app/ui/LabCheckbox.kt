package io.github.smiley4.strategygame.lab.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.composefluent.component.CheckBox

@Composable
@Suppress("FunctionNaming")
fun LabCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    modifier: Modifier = Modifier,
) {
    CheckBox(
        checked = checked,
        label = text,
        modifier = modifier,
        onCheckStateChange = onCheckedChange,
    )
}
