package io.github.smiley4.strategygame.lab.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Text

@Composable
@Suppress("FunctionNaming")
fun LabText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = FluentTheme.colors.text.text.primary,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(text, modifier = modifier, color = color, maxLines = maxLines)
}
