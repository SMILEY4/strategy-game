package io.github.smiley4.strategygame.lab.scenarios

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.smiley4.strategygame.engine.simulation.GameSettings
import io.github.smiley4.strategygame.engine.simulation.WorldGenerationSettings
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.generation.WorldGenerator
import io.github.smiley4.strategygame.lab.app.Scenario
import io.github.smiley4.strategygame.lab.app.canvas.RenderCtx
import io.github.smiley4.strategygame.shared.values.GameId
import kotlin.math.roundToInt

data class TestScenarioState(
    val selectedLayer: String,
    val settings: GameSettings,
    val gameState: GameStateContext
)

object TestScenario : Scenario<TestScenarioState> {

    override val name = "Test Scenario"

    override fun initialState(): TestScenarioState {
        val settings = GameSettings(
            worldGenerationSettings = WorldGenerationSettings(
                chunkRadius = 10,
                worldRadius = 20,
                spawnRadius = 3,
                maxAttemptsHighQualitySpawn = 5,
                maxAttemptsLowQualitySpawn = 5,
            )
        )
        val gameState = WorldGenerator(settings).generate(GameId(), emptyList())
        return TestScenarioState(
            selectedLayer = "terrain",
            settings = settings,
            gameState = gameState
        )
    }

    override fun RenderCtx.render(state: TestScenarioState) {
        structured {
            when (state.selectedLayer) {
                "terrain" -> layerTileTerrain(state.gameState.tiles, null)
                "elevation" -> layerTileElevation(state.gameState.tiles, null)
                "fertility" -> layerTileFertility(state.gameState.tiles, null)
                "tiles" -> layerTileTiles(state.gameState.tiles, null)
                "chunks" -> layerTileChunks(state.gameState.tiles, null)
            }
        }
    }


    @Composable
    override fun Controls(state: TestScenarioState, update: (TestScenarioState) -> Unit) {
        var open by remember { mutableStateOf(false) }
        Column {
            Button(
                onClick = { generateNewWorld(state, update) }
            ) {
                Text("Generate New")
            }
            Slider(
                value = state.settings.worldGenerationSettings.worldRadius.toFloat(),
                onValueChange = {
                    update(
                        state.copy(
                            settings = state.settings.copy(
                                worldGenerationSettings = state.settings.worldGenerationSettings.copy(
                                    worldRadius = it.roundToInt()
                                )
                            )
                        )
                    )
                },
                valueRange = 1f..60f,
                steps = 60 - 1
            )
            Box {
                OutlinedButton({ open = true }) { Text(state.selectedLayer) }
                DropdownMenu(
                    expanded = open,
                    onDismissRequest = { open = false }
                ) {
                    listOf("terrain", "elevation", "fertility", "tiles", "chunks").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                update(state.copy(selectedLayer = option))
                                open = false
                            }
                        )
                    }
                }
            }
        }
    }

    fun generateNewWorld(state: TestScenarioState, update: (TestScenarioState) -> Unit) {
        update(
            state.copy(
                gameState = WorldGenerator(state.settings).generate(GameId(), emptyList())
            )
        )
    }
}