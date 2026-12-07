package io.github.smiley4.strategygame.lab.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
@Suppress("FunctionNaming")
fun HexLabApp(scenarios: List<Scenario<*>>) {
    var selected by remember { mutableStateOf(scenarios.first()) }
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Scenario:")
            Box {
                OutlinedButton({ open = true }) { Text(selected.name) }
                DropdownMenu(open, { open = false }) {
                    scenarios.forEach { s ->
                        DropdownMenuItem(text = { Text(s.name) }, onClick = { selected = s; open = false })
                    }
                }
            }
            Text(
                "drag = pan   scroll = zoom   click = scenario-defined",
                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider()
        key(selected) {
            @Suppress("UNCHECKED_CAST")
            ScenarioView(selected as Scenario<Any?>)
        }
    }
}
