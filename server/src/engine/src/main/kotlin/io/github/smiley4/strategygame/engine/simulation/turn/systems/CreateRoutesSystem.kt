package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Route
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.simulation.turn.tools.Pathfinder

class CreateRoutesSystem : GameSystem {

    private val pathfinder = Pathfinder { _, target, currentCost ->
        if (currentCost > 15) {
            Float.POSITIVE_INFINITY
        }
        var cost = 1f
        when (target.world.elevation) {
            Tile.Elevation.FLAT -> Unit
            Tile.Elevation.HILLS -> cost += 0.4f
            Tile.Elevation.MOUNTAINS -> cost += 1.5f
        }
        when (target.world.terrain) {
            Tile.Terrain.OCEAN -> cost = Float.POSITIVE_INFINITY
            Tile.Terrain.GRASSLAND -> Unit
            Tile.Terrain.FOREST -> cost += 0.5f
            Tile.Terrain.MARSH -> cost += 0.8f
            Tile.Terrain.DESERT -> cost += 0.8f
        }
        cost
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
            .map { (destination, path) ->
                val cost = path.cost
                val value = calculateRouteValue(origin, destination)
                val importance = calculateRouteImportance(origin, destination, path)
                Route(
                    id = Route.Id(),
                    from = origin.id,
                    to = destination.id,
                    tiles = path.tiles.map { it.ref() },
                    travelCost = cost,
                    routeValue = value,
                    importance = importance
                )
            }
            .toList()

        if (routeCandidates.isEmpty()) {
            return emptyList()
        }
        return listOf(routeCandidates.maxBy { it.importance })
    }

    private fun calculateRouteValue(a: Entity, b: Entity): Float {
        return 1f // todo
    }

    private fun calculateRouteImportance(a: Entity, b: Entity, path: Pathfinder.Path): Float {
        return 1f / path.cost
    }


}