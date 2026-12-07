package io.github.smiley4.strategygame.lab.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.smiley4.strategygame.lab.app.canvas.Canvas
import io.github.smiley4.strategygame.lab.app.ui.LabTheme


@Composable
fun <S> ScenarioView(scenario: Scenario<S>) {
    var state by remember(scenario) { mutableStateOf(scenario.initialState()) }
    var hover by remember(scenario) { mutableStateOf<Hex?>(null) }

    Row(Modifier.fillMaxSize()) {
        Column(
            Modifier.width(320.dp).fillMaxHeight().background(LabTheme.palette.surface).padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            scenario.Controls(state) { state = it }
            HorizontalDivider()
            Text("hover: ${hover?.let { "(${it.q}, ${it.r})  " + (scenario.hoverInfo(state, it) ?: "") } ?: "-"}",
                fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            HorizontalDivider()
        }
        VerticalDivider()
        Canvas(
            Modifier.weight(1f),
            onHover = { hover = it },
            onHexClick = { hex, secondary -> state = scenario.onHexClick(state, hex, secondary) },
        ) {
            with(scenario) { render(state) }
        }
    }
}

