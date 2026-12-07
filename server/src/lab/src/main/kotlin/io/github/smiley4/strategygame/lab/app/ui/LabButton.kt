package io.github.smiley4.strategygame.lab.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.composefluent.component.Button
import io.github.composefluent.component.Text

@Composable
@Suppress("FunctionNaming")
fun LabButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        disabled = !enabled,
    ) {
        Text(text)
    }
}
