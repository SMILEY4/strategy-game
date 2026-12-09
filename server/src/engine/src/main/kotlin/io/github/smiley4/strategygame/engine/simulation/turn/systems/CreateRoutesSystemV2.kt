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

class CreateRoutesSystemV2(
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


    override fun execute(gameState: GameStateContext) {

        val pathfinder = Pathfinder { _, target, currentCost ->
            if (currentCost > 15) {
                Float.POSITIVE_INFINITY
            }
            1f
                .let { it + (travelCostElevation[target.world.elevation] ?: Float.POSITIVE_INFINITY) }
                .let { it + (travelCostTerrain[target.world.terrain] ?: Float.POSITIVE_INFINITY) }
                .let { it * routeTravelCostModifier(target, gameState.routes) }
        }

        val createdRoutePairs = gameState.routes.map { it.from to it.to }.toMutableList()

        fun existsRoute(route: Route): Boolean {
            return createdRoutePairs.any {
                (it.first == route.from && it.second == route.to) || (it.second == route.from && it.first == route.to)
            }
        }

        fun hasRoute(entity: Entity.Id): Boolean {
            return createdRoutePairs.any { it.first == entity || it.second == entity }
        }

        fun createRoute(route: Route) {
            gameState.routes.add(route)
            createdRoutePairs.add(route.from to route.to)
        }

        val routeCandidates = getValidPairs(gameState)
            .asSequence()
            .map { (thisEntity, otherEntity) ->
                (thisEntity to otherEntity) to pathfinder.find(gameState.tiles, thisEntity.position, otherEntity.position)
            }
            .mapNotNull { (pair, path) -> if (path == null) null else (pair to path) }
            .map { (pair, path) ->
                Route(
                    id = Route.Id(),
                    from = pair.first.id,
                    to = pair.second.id,
                    tiles = path.tiles.map { it.ref() },
                    value = calculateRouteValue(pair.first, pair.second, path),
                )
            }
            .sortedByDescending { it.value }
            .toMutableList()

        routeCandidates.forEach { route ->
            if (!hasRoute(route.from) || !hasRoute(route.to)) {
                createRoute(route)
            }
        }

//        var additionalCreatedCount = 0
//        routeCandidates
//            .takeWhile { additionalCreatedCount < gameState.entities.size }
//            .forEach { route ->
//                if (!existsRoute(route)) {
//                    createRoute(route)
//                    additionalCreatedCount++
//                }
//            }

    }


    private fun getValidPairs(gameState: GameStateContext): List<Pair<Entity, Entity>> {

        val routeEntities = gameState.entities.filter { it.hasComponent<EntityComponent.RouteConnectivity>() }

        val pairs = mutableListOf<Pair<Entity, Entity>>()

        fun addPair(a: Entity, b: Entity) {
            if (pairs.any { it.first == a && it.second == b }) {
                return
            }
            if (pairs.any { it.second == a && it.first == b }) {
                return
            }
            if (gameState.routes.any { route -> (route.from == a.id && route.to == b.id) || (route.from == b.id && route.to == a.id) }) {
                return
            }
            pairs.add(a to b)
        }

        routeEntities.forEach { thisEntity ->

            // find closes valid entity
            routeEntities
                .filter { thisEntity != it }
                .minByOrNull { otherEntity -> thisEntity.position.position.distance(otherEntity.position.position) }
                ?.also { addPair(thisEntity, it) }

            // find other nearby valid entities
            routeEntities.forEach { otherEntity ->
                if (thisEntity != otherEntity && thisEntity.position.position.distance(otherEntity.position.position) <= 8) {
                    addPair(thisEntity, otherEntity)
                }
            }
        }

        return pairs
    }

    private fun routeTravelCostModifier(tile: Tile, routes: List<Route>): Float {
        val hasPath = routes.any { route ->
            route.tiles.any { it.id == tile.id }
        }
        return if (hasPath) 0.6f else 1.0f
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