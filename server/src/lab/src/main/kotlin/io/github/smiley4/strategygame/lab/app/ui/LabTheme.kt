package io.github.smiley4.strategygame.lab.app.ui

import androidx.compose.runtime.Composable
import io.github.composefluent.ExperimentalFluentApi
import io.github.composefluent.FluentTheme

@Composable
@OptIn(ExperimentalFluentApi::class)
@Suppress("FunctionNaming")
fun LabTheme(content: @Composable () -> Unit) {
    FluentTheme(
        useAcrylicPopup = false,
        compactMode = true,
        content = content,
    )
}
