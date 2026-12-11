
package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.distance
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Route
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.simulation.turn.tools.Pathfinder
import jdk.internal.org.jline.reader.Candidate

class CreateRoutesSystemV3(
    private val entityDefinitionRegistry: EntityDefinitionRegistry
) : GameSystem {

    companion object {
        private const val MAX_PATH_COST = 40f
        private const val MAX_CANDIDATE_DISTANCE = 15f
        private const val EXISTING_ROUTE_TILE_COST_MODIFIER = 0.6f
    }

    private val travelCostElevation = mapOf(
        Tile.Elevation.FLAT to 0.0f,
        Tile.Elevation.HILLS to 1.0f,
        Tile.Elevation.MOUNTAINS to 2.0f,
    )

    private val travelCostTerrain = mapOf(
        Tile.Terrain.OCEAN to Float.POSITIVE_INFINITY,
        Tile.Terrain.GRASSLAND to 0.0f,
        Tile.Terrain.FOREST to 0.5f,
        Tile.Terrain.MARSH to 2.0f,
        Tile.Terrain.DESERT to 1.0f,
    )

    private val locationTypeBaseValue = mapOf(
        EntityDefinitionRegistry.KEY_SETTLEMENT to 10.0f,
        EntityDefinitionRegistry.KEY_CASTLE to 5.0f,
        EntityDefinitionRegistry.KEY_MINE to 4.0f,
        EntityDefinitionRegistry.KEY_QUARRY to 3.0f,
        EntityDefinitionRegistry.KEY_FARMSTEAD to 2.0f,
        EntityDefinitionRegistry.KEY_CONSTRUCTION_PROJECT to 0.1f,
    )

    private val connectionTypeMultiplier = mapOf(
        (EntityDefinition.Category.SETTLEMENT to EntityDefinition.Category.SETTLEMENT) to 1.0f,
        (EntityDefinition.Category.SETTLEMENT to EntityDefinition.Category.CASTLE) to 0.8f,
        (EntityDefinition.Category.SETTLEMENT to EntityDefinition.Category.ECONOMIC_PRODUCER) to 1.0f,
        (EntityDefinition.Category.CASTLE to EntityDefinition.Category.CASTLE) to 0.5f,
        (EntityDefinition.Category.CASTLE to EntityDefinition.Category.ECONOMIC_PRODUCER) to 0.7f,
        (EntityDefinition.Category.ECONOMIC_PRODUCER to EntityDefinition.Category.ECONOMIC_PRODUCER) to 0.3f,
    )


    override fun execute(gameState: GameStateContext) {

        gameState.entities.filter { it.hasComponent<EntityComponent.RouteConnectivity>() }.forEach { entity ->

        }

    }
}
