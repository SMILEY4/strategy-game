package io.github.smiley4.strategygame.lab

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.DpSize
import io.github.smiley4.strategygame.lab.app.HexLabApp
import io.github.smiley4.strategygame.lab.app.Scenario
import io.github.smiley4.strategygame.lab.app.ui.LabTheme
import io.github.composefluent.background.Mica
import io.github.smiley4.strategygame.lab.scenarios.ReachabilityScenario
import io.github.smiley4.strategygame.lab.scenarios.RouteGenerationScenario
import io.github.smiley4.strategygame.lab.scenarios.TestScenario

val scenarios: List<Scenario<*>> = listOf(
    ReachabilityScenario,
    TestScenario,
    RouteGenerationScenario,
)

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Lab",
        state = rememberWindowState(size = DpSize(1300.dp, 850.dp)),
    ) {
        LabTheme {
            Mica(Modifier.fillMaxSize()) {
                HexLabApp(scenarios)
            }
        }
    }
}
