package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Route
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.simulation.turn.tools.Pathfinder

class CreateRoutesSystemV1(
    private val entityDefinitionRegistry: EntityDefinitionRegistry
) : GameSystem {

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
        (EntityDefinition.Category.SETTLEMENT to EntityDefinition.Category.ECONOMIC_PRODUCER) to 1f,
        (EntityDefinition.Category.CASTLE to EntityDefinition.Category.SETTLEMENT) to 0.8f,
        (EntityDefinition.Category.CASTLE to EntityDefinition.Category.CASTLE) to 0.5f,
        (EntityDefinition.Category.CASTLE to EntityDefinition.Category.ECONOMIC_PRODUCER) to 0.7f,
        (EntityDefinition.Category.ECONOMIC_PRODUCER to EntityDefinition.Category.SETTLEMENT) to 1f,
        (EntityDefinition.Category.ECONOMIC_PRODUCER to EntityDefinition.Category.CASTLE) to 0.7f,
        (EntityDefinition.Category.ECONOMIC_PRODUCER to EntityDefinition.Category.ECONOMIC_PRODUCER) to 0.3f,
    )

    private fun routeTravelCostModifier(tile: Tile, routes: List<Route>): Float {
        val hasPath = routes.any { route ->
            route.tiles.any { it.id == tile.id }
        }
        return if (hasPath) 0.6f else 1.0f
    }


    override fun execute(gameState: GameStateContext) {

        gameState.entities
            .filter { it.hasComponent<EntityComponent.RouteConnectivity>() }
            .forEach { entity -> update(gameState, entity) }

    }

    private fun update(gameState: GameStateContext, entity: Entity) {
        calculateRoutes(gameState, entity).forEach { newRoute ->
            gameState.routes.add(newRoute)
        }
    }

    private fun calculateRoutes(gameState: GameStateContext, origin: Entity): List<Route> {

        val pathfinder = Pathfinder { _, target, currentCost ->
            if (currentCost > 15) {
                Float.POSITIVE_INFINITY
            }
            1f
                .let { it + (travelCostElevation[target.world.elevation] ?: Float.POSITIVE_INFINITY) }
                .let { it + (travelCostTerrain[target.world.terrain] ?: Float.POSITIVE_INFINITY) }
                .let { it * routeTravelCostModifier(target, gameState.routes) }
        }

        val alreadyConnectedEntityIds = gameState.routes
            .filter { route -> route.from == origin.id || route.to == origin.id }
            .map { if (it.from == origin.id) it.to else it.from }
            .map { it }
            .toSet()

        val routeCandidates = gameState.entities
            .asSequence()
            .filter { it.id != origin.id }
            .filter { it.hasComponent<EntityComponent.RouteConnectivity>() }
            .filter { !alreadyConnectedEntityIds.contains(it.id) }
            .map { it to pathfinder.find(gameState.tiles, origin.position, it.position) }
            .mapNotNull { if (it.second == null) null else (it.first to it.second!!) }
            // todo: discard routes that follow existing routes 100%, i.e. all tiles already have a route
            .map { (destination, path) ->
                Route(
                    id = Route.Id(),
                    from = origin.id,
                    to = destination.id,
                    tiles = path.tiles.map { it.ref() },
                    value = calculateRouteValue(origin, destination, path),
                )
            }
            .toList()

        if (routeCandidates.isEmpty()) {
            return emptyList()
        }
        return listOf(routeCandidates.maxBy { it.value })
//        return routeCandidates
    }

    private fun calculateRouteValue(a: Entity, b: Entity, path: Pathfinder.Path): Float {

        val definitionA = entityDefinitionRegistry.get(a.definition)
        val definitionB = entityDefinitionRegistry.get(b.definition)

        // route travel cost
        val travelCost = path.cost

        // route connection type multiplier
        val connectionTypeMultiplier = connectionTypeMultiplier[definitionA.category to definitionB.category] ?: Float.POSITIVE_INFINITY

        // location base importance
        val baseA = locationTypeBaseValue[definitionA.key] ?: Float.POSITIVE_INFINITY
        val baseB = locationTypeBaseValue[definitionB.key] ?: Float.POSITIVE_INFINITY

        // location tier multiplier
        val tierMultiplierA = 1f
        val tierMultiplierB = 1f

        // location importance
        val importanceA = baseA * tierMultiplierA
        val importanceB = baseB * tierMultiplierB

        // route importance
        return ((importanceA + importanceB) * connectionTypeMultiplier) / travelCost
    }

}