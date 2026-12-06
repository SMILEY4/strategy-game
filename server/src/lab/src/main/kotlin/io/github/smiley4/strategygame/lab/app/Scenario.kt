package io.github.smiley4.strategygame.lab.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** One test case. S should be an immutable value (data class) so undo/redo is free. */
interface Scenario<S> {
    val name: String
    fun initialState(): S
    fun RenderCtx.render(state: S)


    /** Sidebar controls. Call update(newState) to commit a change (it becomes an undo step). */
    @Composable
    fun Controls(state: S, update: (S) -> Unit) {
    }


    /** Left or right click on a hex. Return the new state. */
    fun onHexClick(state: S, hex: Hex, secondary: Boolean): S = state


    /** Optional text shown in the sidebar while hovering a hex. */
    fun hoverInfo(state: S, hex: Hex): String? = null
}

class History<S>(initial: S) {
    private val states = mutableStateListOf(initial)
    private var index by mutableStateOf(0)
    val current get() = states[index]
    val canUndo get() = index > 0
    val canRedo get() = index < states.lastIndex
    fun push(s: S) {
        if (s == current) return
        while (states.lastIndex > index) states.removeAt(states.lastIndex)
        states.add(s); index++
    }

    fun undo() {
        if (canUndo) index--
    }

    fun redo() {
        if (canRedo) index++
    }
}


@Composable
fun <S> ScenarioView(sc: Scenario<S>) {
    var hist by remember(sc) { mutableStateOf(History(sc.initialState())) }
    var hover by remember(sc) { mutableStateOf<Hex?>(null) }
    val state = hist.current

    Row(Modifier.fillMaxSize()) {
        Column(
            Modifier.width(320.dp).fillMaxHeight().padding(12.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton({ hist.undo() }, enabled = hist.canUndo) { Text("Undo") }
                OutlinedButton({ hist.redo() }, enabled = hist.canRedo) { Text("Redo") }
                OutlinedButton({ hist = History(sc.initialState()) }) { Text("Reset") }
            }
            sc.Controls(state) { hist.push(it) }
            HorizontalDivider()
            Text("hover: ${hover?.let { "(${it.q}, ${it.r})  " + (sc.hoverInfo(state, it) ?: "") } ?: "-"}",
                fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            HorizontalDivider()
            SelectionContainer {
                Text(pretty(state.toString()), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            }
        }
        VerticalDivider()
        HexCanvas(
            Modifier.weight(1f),
            onHover = { hover = it },
            onHexClick = { hex, secondary -> hist.push(sc.onHexClick(hist.current, hex, secondary)) },
        ) {
            with(sc) { render(state) }
        }
    }
}


@Composable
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


/** Indents a data-class toString() so the state inspector is readable. */
fun pretty(s: String): String = buildString {
    var depth = 0
    for (c in s) when (c) {
        '(', '[', '{' -> {
            append(c); depth++; append('\n').append("  ".repeat(depth))
        }
        ')', ']', '}' -> {
            depth = (depth - 1).coerceAtLeast(0); append('\n').append("  ".repeat(depth)).append(c)
        }
        ',' -> {
            append(c); append('\n').append("  ".repeat(depth))
        }
        ' ' -> if (isNotEmpty() && last() != ' ' && !endsWith("\n" + "  ".repeat(depth))) append(c)
        else -> append(c)
    }
}
