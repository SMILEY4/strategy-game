package io.github.smiley4.strategygame.lab

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.DpSize
import io.github.smiley4.strategygame.lab.app.HexLabApp
import io.github.smiley4.strategygame.lab.app.Scenario
import io.github.smiley4.strategygame.lab.scenarios.ReachabilityScenario
import io.github.smiley4.strategygame.lab.scenarios.TestScenario

val scenarios: List<Scenario<*>> = listOf(
    ReachabilityScenario,
    TestScenario,
)

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Lab",
        state = rememberWindowState(size = DpSize(1300.dp, 850.dp)),
    ) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = Color(0xFF315D85),
                onPrimary = Color.White,
                surface = Color(0xFFF4F5F6),
                background = Color(0xFFF4F5F6),
                surfaceVariant = Color(0xFFE5E8EB),
            ),
            typography = MaterialTheme.typography.copy(
                bodySmall = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            ),
        ) {
            HexLabApp(scenarios)
        }
    }
}
