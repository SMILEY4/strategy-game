package io.github.smiley4.strategygame.lab

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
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
        MaterialTheme { HexLabApp(scenarios) }
    }
}
