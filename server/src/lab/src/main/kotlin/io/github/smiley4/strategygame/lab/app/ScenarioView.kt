package io.github.smiley4.strategygame.lab.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.smiley4.strategygame.lab.app.canvas.Canvas
import io.github.smiley4.strategygame.lab.app.ui.LabSeparator
import io.github.smiley4.strategygame.lab.app.ui.LabText


@Composable
fun <S> ScenarioView(scenario: Scenario<S>) {
    var state by remember(scenario) { mutableStateOf(scenario.initialState()) }
    var hover by remember(scenario) { mutableStateOf<Hex?>(null) }

    Row(Modifier.fillMaxSize()) {
        Column(
            Modifier.width(320.dp).fillMaxHeight().padding(12.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            scenario.Controls(state) { state = it }
            LabSeparator()
            LabText("hover: ${hover?.let { "(${it.q}, ${it.r})  " + (scenario.hoverInfo(state, it) ?: "") } ?: "-"}")
            LabSeparator()
        }
        androidx.compose.foundation.layout.Spacer(
            Modifier.fillMaxHeight().width(1.dp).background(FluentTheme.colors.stroke.divider.default),
        )
        Canvas(
            Modifier.weight(1f),
            onHover = { hover = it },
            onHexClick = { hex, secondary -> state = scenario.onHexClick(state, hex, secondary) },
        ) {
            with(scenario) { render(state) }
        }
    }
}
