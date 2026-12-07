package io.github.smiley4.strategygame.lab.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.smiley4.strategygame.lab.app.ui.LabRow
import io.github.smiley4.strategygame.lab.app.ui.LabSelect
import io.github.smiley4.strategygame.lab.app.ui.LabSeparator
import io.github.smiley4.strategygame.lab.app.ui.LabText
import io.github.smiley4.strategygame.lab.app.ui.LabTheme


@Composable
@Suppress("FunctionNaming")
fun HexLabApp(scenarios: List<Scenario<*>>) {
    var selected by remember { mutableStateOf(scenarios.first()) }
    Column(Modifier.fillMaxSize().background(LabTheme.palette.background)) {
        LabRow(Modifier.padding(8.dp)) {
            LabText("Scenario:")
            LabSelect(selected, scenarios, { selected = it }, modifier = Modifier.width(220.dp)) { it.name }
            LabText("drag = pan   scroll = zoom   click = scenario-defined")
        }
        LabSeparator()
        key(selected) {
            @Suppress("UNCHECKED_CAST")
            ScenarioView(selected as Scenario<Any?>)
        }
    }
}
