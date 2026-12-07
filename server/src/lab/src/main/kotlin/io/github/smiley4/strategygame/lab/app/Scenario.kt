package io.github.smiley4.strategygame.lab.app

import androidx.compose.runtime.Composable
import io.github.smiley4.strategygame.lab.app.canvas.RenderCtx

interface Scenario<S> {
    val name: String
    fun initialState(): S
    fun RenderCtx.render(state: S)


    /** Sidebar controls. Call update(newState) to commit a change. */
    @Composable
    fun Controls(state: S, update: (S) -> Unit) {
    }


    /** Left or right click on a hex. Return the new state. */
    fun onHexClick(state: S, hex: Hex, secondary: Boolean): S = state


    /** Optional text shown in the sidebar while hovering a hex. */
    fun hoverInfo(state: S, hex: Hex): String? = null
}

