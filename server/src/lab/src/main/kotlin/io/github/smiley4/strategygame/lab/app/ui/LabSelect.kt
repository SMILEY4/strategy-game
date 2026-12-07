package io.github.smiley4.strategygame.lab.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.composefluent.component.ComboBox

@Composable
@Suppress("FunctionNaming")
fun <T> LabSelect(
    value: T,
    options: List<T>,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: ((T) -> String) = { it.toString() },
) {
    val labels = options.map(label)
    ComboBox(
        modifier = modifier,
        items = labels,
        selected = options.indexOf(value).takeIf { it >= 0 },
        onSelectionChange = { index, _ -> onSelected(options[index]) },
    )
}
