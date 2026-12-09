package io.github.smiley4.strategygame.lab.scenarios

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.smiley4.strategygame.engine.simulation.GameSettings
import io.github.smiley4.strategygame.engine.simulation.WorldGenerationSettings
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Route
import io.github.smiley4.strategygame.engine.simulation.generation.WorldGenerator
import io.github.smiley4.strategygame.engine.simulation.turn.systems.CreateRoutesSystem
import io.github.smiley4.strategygame.lab.app.Hex
import io.github.smiley4.strategygame.lab.app.Scenario
import io.github.smiley4.strategygame.lab.app.canvas.RenderCtx
import io.github.smiley4.strategygame.lab.app.ui.LabButton
import io.github.smiley4.strategygame.lab.app.ui.LabCheckbox
import io.github.smiley4.strategygame.lab.app.ui.LabColumn
import io.github.smiley4.strategygame.lab.app.ui.LabSelect
import io.github.smiley4.strategygame.lab.app.ui.LabSeparator
import io.github.smiley4.strategygame.lab.app.ui.LabText
import io.github.smiley4.strategygame.shared.values.GameId
import io.github.smiley4.strategygame.shared.values.UserId
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.Color as DomainColor

data class RouteGenerationState(
    val gameState: GameStateContext,
    val selectedDefinition: EntityDefinition.Key,
    val showTerrain: Boolean,
    val showRoutes: Boolean,
    val selectedRoute: Route.Id?,
    val revision: Int = 0,
)

object RouteGenerationScenario : Scenario<RouteGenerationState> {

    private val definitions = listOf(
        EntityDefinitionRegistry.KEY_SETTLEMENT,
        EntityDefinitionRegistry.KEY_CASTLE,
        EntityDefinitionRegistry.KEY_MINE,
        EntityDefinitionRegistry.KEY_QUARRY,
        EntityDefinitionRegistry.KEY_FARMSTEAD,
    )
    private val definitionNames = mapOf(
        EntityDefinitionRegistry.KEY_SETTLEMENT to "Settlement",
        EntityDefinitionRegistry.KEY_CASTLE to "Castle",
        EntityDefinitionRegistry.KEY_MINE to "Mine",
        EntityDefinitionRegistry.KEY_QUARRY to "Quarry",
        EntityDefinitionRegistry.KEY_FARMSTEAD to "Farmstead",
    )
    private val routeColors = listOf(
        Color(0xFFE53935),
        Color(0xFF8E24AA),
        Color(0xFF1565C0),
        Color(0xFF00897B),
        Color(0xFFF57C00),
    )

    override val name = "Route Generation"

    override fun initialState() = RouteGenerationState(
        gameState = generateWorld(),
        selectedDefinition = definitions.first(),
        showTerrain = true,
        showRoutes = true,
        selectedRoute = null,
    )


    @Composable
    override fun Controls(state: RouteGenerationState, update: (RouteGenerationState) -> Unit) {
        LabColumn {
            LabText("Route generation", color = Color(0xFF0078D4))

            LabSeparator()

            LabSelect(
                value = state.selectedDefinition,
                options = definitions,
                onSelected = { update(state.copy(selectedDefinition = it)) },
                label = { definitionNames.getValue(it) },
            )
            LabText("left click: place entity / right click: remove entity")

            LabSeparator()

            LabButton("Step Turn") {
                CreateRoutesSystem(EntityDefinitionRegistry()).execute(state.gameState)
                update(
                    state.copy(
                        gameState = state.gameState,
                        selectedRoute = state.gameState.routes.firstOrNull()?.id,
                        revision = state.revision + 1,
                    ),
                )
            }
            LabButton("Clear routes") {
                state.gameState.routes.clear()
                update(state.copy(gameState = state.gameState, selectedRoute = null, revision = state.revision + 1))
            }
            LabButton("New world") {
                update(state.copy(gameState = generateWorld(), selectedRoute = null, revision = state.revision + 1))
            }

            LabSeparator()

            LabCheckbox(
                checked = state.showTerrain,
                onCheckedChange = { update(state.copy(showTerrain = it)) },
                text = "Show terrain",
            )
            LabCheckbox(
                checked = state.showRoutes,
                onCheckedChange = { update(state.copy(showRoutes = it)) },
                text = "Show routes",
            )

            if (state.gameState.routes.isNotEmpty()) {
                LabSeparator()
                val selected = state.gameState.routes.find { it.id == state.selectedRoute }
                    ?: state.gameState.routes.first()
                LabSelect(
                    value = selected,
                    options = state.gameState.routes,
                    onSelected = { update(state.copy(selectedRoute = it.id)) },
                    label = { "${it.from.id} → ${it.to.id}" },
                )
                LabText("from: ${selected.from.id}")
                LabText("to: ${selected.to.id}")
                LabText("value: ${"%.2f".format(selected.value)}")
            }

        }
    }

    override fun RenderCtx.render(state: RouteGenerationState) {
        structured {
            if (state.showTerrain) {
                layerTileTerrain(state.gameState.tiles, null)
            } else {
                layerDirect {
                    state.gameState.tiles.forEach { tile ->
                        fillHex(Hex(tile.position.q, tile.position.r), Color(0xFFE1E1E1))
                    }
                }
            }

            if (state.showRoutes) {
                layerDirect {
                    val maximumImportance = state.gameState.routes
                        .maxOfOrNull { it.value }
                        ?.coerceAtLeast(0.0001f)
                        ?: 1f
                    state.gameState.routes.forEachIndexed { index, route ->
                        val selected = route.id == state.selectedRoute
                        val color = if (selected) Color(0xFFFFC107) else routeColors[index % routeColors.size]
                        val importanceWidth = 2f + 15f * (route.value / maximumImportance).coerceIn(0f, 1f)
                        val width = importanceWidth + if (selected) 2f else 0f
                        route.tiles
                            .map { Hex(it.position.q, it.position.r) }
                            .zipWithNext()
                            .forEach { (from, to) -> line(from, to, color, width) }
                    }
                }
            }

            layerDirect {
                state.gameState.entities.forEachIndexed { index, entity ->
                    val hex = Hex(entity.position.position.q, entity.position.position.r)
                    val color = routeColors[index % routeColors.size]
                    circle(hex, color, 0.32f)
                    outlineHex(hex, Color.Black, 2f)
                    text(hex, definitionNames[entity.definition] ?: "?", Color.Black, dy = 0.7f, fontSize = 10f)
                }
            }
        }
    }

    override fun onHexClick(state: RouteGenerationState, hex: Hex, secondary: Boolean): RouteGenerationState {
        val gameState = state.gameState
        val tile = gameState.tiles.find { it.position.q == hex.q && it.position.r == hex.r } ?: return state
        val existing = gameState.entities.filter { it.position.id == tile.id }

        if (secondary) {
            gameState.entities.removeAll(existing.toSet())
        } else if (existing.isEmpty()) {
            val owner = gameState.realms.first().id
            val components = listOf<EntityComponent>(EntityComponent.RouteConnectivity)
            gameState.entities += Entity(
                id = Entity.Id(),
                definition = state.selectedDefinition,
                owner = owner,
                position = tile.ref(),
                components = components,
            )
        }
        gameState.routes.clear()
        return state.copy(gameState = gameState, selectedRoute = null, revision = state.revision + 1)
    }

    override fun hoverInfo(state: RouteGenerationState, hex: Hex): String? {
        val tile = state.gameState.tiles.find { it.position.q == hex.q && it.position.r == hex.r } ?: return null
        val entities = state.gameState.entities.filter { it.position.id == tile.id }
        return "${tile.world.terrain} / ${tile.world.elevation}, entities=${entities.size}"
    }

    private fun generateWorld(): GameStateContext {
        val settings = GameSettings(
            worldGenerationSettings = WorldGenerationSettings(
                chunkRadius = 10,
                worldRadius = 20,
                spawnRadius = 3,
                maxAttemptsHighQualitySpawn = 5,
                maxAttemptsLowQualitySpawn = 5,
            ),
        )
        val world = WorldGenerator(settings).generate(GameId(), listOf(UserId()))
        if (world.realms.isEmpty()) {
            world.realms += Realm(
                id = Realm.Id(),
                user = UserId(),
                color = DomainColor(0x33u, 0x66u, 0x99u),
                spawnLocation = world.tiles.first().position,
            )
        }
        return world
    }

}
