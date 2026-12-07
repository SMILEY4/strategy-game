package io.github.smiley4.strategygame.lab.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LabPalette(
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val border: Color,
    val borderStrong: Color,
    val accent: Color,
    val accentText: Color,
    val text: Color,
    val mutedText: Color,
    val disabled: Color,
)

data class LabMetrics(
    val controlHeight: androidx.compose.ui.unit.Dp = 26.dp,
    val controlPadding: androidx.compose.ui.unit.Dp = 8.dp,
    val cornerRadius: androidx.compose.ui.unit.Dp = 3.dp,
    val gap: androidx.compose.ui.unit.Dp = 6.dp,
)

private val DefaultLabPalette = LabPalette(
    background = Color(0xFFE9EAEC),
    surface = Color(0xFFF7F7F7),
    surfaceRaised = Color.White,
    border = Color(0xFFB8BCC1),
    borderStrong = Color(0xFF858B92),
    accent = Color(0xFF35658D),
    accentText = Color.White,
    text = Color(0xFF25282B),
    mutedText = Color(0xFF62686E),
    disabled = Color(0xFFBFC3C7),
)

private val DefaultLabBody = TextStyle(
    color = DefaultLabPalette.text,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    fontFamily = FontFamily.SansSerif,
)

val LocalLabPalette = staticCompositionLocalOf { DefaultLabPalette }
val LocalLabMetrics = staticCompositionLocalOf { LabMetrics() }
val LocalLabBody = staticCompositionLocalOf { DefaultLabBody }

object LabTheme {
    val palette: LabPalette
        @Composable get() = LocalLabPalette.current

    val metrics: LabMetrics
        @Composable get() = LocalLabMetrics.current

    val body: TextStyle
        @Composable get() = LocalLabBody.current
}

@Composable
fun LabTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalLabPalette provides DefaultLabPalette,
        LocalLabMetrics provides LabMetrics(),
        LocalLabBody provides DefaultLabBody,
        content = content,
    )
}
