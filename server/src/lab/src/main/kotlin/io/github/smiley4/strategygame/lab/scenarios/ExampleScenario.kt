package io.github.smiley4.strategygame.lab.scenarios

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import io.github.smiley4.strategygame.lab.app.Hex
import io.github.smiley4.strategygame.lab.app.canvas.RenderCtx
import io.github.smiley4.strategygame.lab.app.Scenario
import io.github.smiley4.strategygame.lab.app.ui.LabButton
import io.github.smiley4.strategygame.lab.app.ui.LabColumn
import io.github.smiley4.strategygame.lab.app.ui.LabSlider
import io.github.smiley4.strategygame.lab.app.ui.LabText
import kotlin.math.roundToInt

data class ReachState(
    val radius: Int = 7,
    val origin: Hex = Hex(0, 0),
    val range: Int = 4,
    val walls: Set<Hex> = emptySet(),
    val target: Hex? = null,
)

/** Demo: BFS reachability heatmap. Replace the BFS with the algorithm you're actually prototyping. */
object ReachabilityScenario : Scenario<ReachState> {

    override val name = "Demo: reachability (BFS)"

    override fun initialState() = ReachState(walls = setOf(
        Hex(1, 0),
        Hex(1, -1),
        Hex(0, 1),
        Hex(-1, 2)
    ))

    private fun reach(s: ReachState): Map<Hex, Int> {
        val grid = Hex.area(s.radius).toSet()
        val dist = mutableMapOf(s.origin to 0)
        val queue = ArrayDeque(listOf(s.origin))
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            val d = dist.getValue(cur)
            if (d >= s.range) continue
            for (n in cur.neighbors()) {
                if (n in grid && n !in s.walls && n !in dist) { dist[n] = d + 1; queue.addLast(n) }
            }
        }
        return dist
    }

    override fun RenderCtx.render(state: ReachState) {
        val dist = reach(state)
        for (h in Hex.area(state.radius)) {
            val d = dist[h]
            val color = when {
                h in state.walls -> Color(0xFF444444)
                d != null -> lerp(Color(0xFF8FD18F), Color(0xFFF2E27A), d / state.range.coerceAtLeast(1).toFloat())
                else -> Color(0xFFDDDDDD)
            }
            fillHex(h, color)
            if (d != null && h !in state.walls) text(h, "$d")
        }
        state.target?.let { line(state.origin, it, Color.Red); outlineHex(it, Color.Red, 3f) }
        circle(state.origin, Color(0xFF2255CC))
    }

    @Composable
    override fun Controls(state: ReachState, update: (ReachState) -> Unit) {
        LabColumn {
            LabSlider(
                value = state.range.toFloat(),
                onValueChange = { update(state.copy(range = it.roundToInt())) },
                valueRange = 0f..10f,
                steps = 9,
                label = "Move range",
                valueText = state.range.toString(),
            )
            LabButton("Clear walls") { update(state.copy(walls = emptySet())) }
            LabText("left click: move origin / right click: toggle wall")
        }
    }

    override fun onHexClick(state: ReachState, hex: Hex, secondary: Boolean): ReachState = when {
        hex.distanceTo(Hex(0, 0)) > state.radius -> state
        secondary -> state.copy(walls = if (hex in state.walls) state.walls - hex else state.walls + hex)
        else -> state.copy(origin = hex, target = hex)
    }

    override fun hoverInfo(state: ReachState, hex: Hex) =
        "dist from origin = ${hex.distanceTo(state.origin)}" + if (hex in reach(state)) " (reachable)" else ""
}
