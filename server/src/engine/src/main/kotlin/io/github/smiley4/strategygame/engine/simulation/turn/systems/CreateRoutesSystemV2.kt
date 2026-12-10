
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

    companion object {
        private const val MAX_PATH_COST = 40f
        private const val MAX_CANDIDATE_DISTANCE = 15f

        private const val MIN_ADDITIONAL_ROUTE_VALUE = 4.5f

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

    private data class Candidate(
        val route: Route,
        val value: Float,
        val pathCost: Float,
    )

    /**
     * Tracks which locations are already connected through routes.
     */
    private class DisjointSet<T> {

        private val parents = mutableMapOf<T, T>()

        fun add(value: T) {
            parents.putIfAbsent(value, value)
        }

        fun find(value: T): T {
            val parent = parents[value] ?: value.also { add(it) }

            if (parent == value) {
                return value
            }

            val root = find(parent)
            parents[value] = root
            return root
        }

        fun union(a: T, b: T) {
            val rootA = find(a)
            val rootB = find(b)

            if (rootA != rootB) {
                parents[rootB] = rootA
            }
        }

        fun connected(a: T, b: T): Boolean {
            return find(a) == find(b)
        }
    }

    override fun execute(gameState: GameStateContext) {

        val routeEntities = gameState.entities
            .filter { it.hasComponent<EntityComponent.RouteConnectivity>() }

        val settlements = routeEntities.filter {
            entityDefinitionRegistry.get(it.definition).key ==
                    EntityDefinitionRegistry.KEY_SETTLEMENT
        }

        val pathfinder = Pathfinder { _, target, currentCost ->

            val tileCost =
                1f +
                        (travelCostElevation[target.world.elevation] ?: Float.POSITIVE_INFINITY) +
                        (travelCostTerrain[target.world.terrain] ?: Float.POSITIVE_INFINITY)

            val routeModifier = routeTravelCostModifier(target, gameState.routes)

            val totalCost = currentCost + tileCost * routeModifier

            if (totalCost > MAX_PATH_COST) {
                Float.POSITIVE_INFINITY
            } else {
                tileCost * routeModifier
            }
        }

        val existingRoutePairs = gameState.routes
            .map { setOf(it.from, it.to) }
            .toMutableSet()

        fun hasDirectRoute(a: Entity.Id, b: Entity.Id): Boolean {
            return setOf(a, b) in existingRoutePairs
        }

        fun hasAnyDirectRoute(entity: Entity.Id): Boolean {
            return existingRoutePairs.any { entity in it }
        }

        val components = DisjointSet<Entity.Id>()

        routeEntities.forEach {
            components.add(it.id)
        }

        gameState.routes.forEach {
            components.union(it.from, it.to)
        }

        fun createCandidate(a: Entity, b: Entity): Candidate? {

            if (a == b || hasDirectRoute(a.id, b.id)) {
                return null
            }

            val path = pathfinder.find(
                gameState.tiles,
                a.position,
                b.position
            ) ?: return null

            val value = calculateRouteValue(a, b, path)
                ?: return null

            return Candidate(
                route = Route(
                    id = Route.Id(),
                    from = a.id,
                    to = b.id,
                    tiles = path.tiles.map { it.ref() },
                    value = value,
                ),
                value = value,
                pathCost = path.cost,
            )
        }

        fun createRoute(candidate: Candidate) {
            gameState.routes.add(candidate.route)

            existingRoutePairs.add(
                setOf(candidate.route.from, candidate.route.to)
            )

            components.union(
                candidate.route.from,
                candidate.route.to
            )
        }

        // ---------------------------------------------------------
        // PASS 1: Build the settlement network.
        // ---------------------------------------------------------

        val settlementCandidates = mutableListOf<Candidate>()

        settlements.forEachIndexed { index, a ->
            settlements.drop(index + 1).forEach { b ->

                val distance = a.position.position.distance(
                    b.position.position
                )

                if (distance <= MAX_CANDIDATE_DISTANCE) {
                    createCandidate(a, b)?.let {
                        settlementCandidates.add(it)
                    }
                }
            }
        }

        val sortedSettlementCandidates = settlementCandidates
            .sortedByDescending { it.value }

        // First, connect settlements that are not already connected.
        sortedSettlementCandidates.forEach { candidate ->

            if (!components.connected(
                    candidate.route.from,
                    candidate.route.to
                )
            ) {
                createRoute(candidate)
            }
        }

        // Then, allow valuable alternative settlement routes.
        sortedSettlementCandidates.forEach { candidate ->

            if (!hasDirectRoute(
                    candidate.route.from,
                    candidate.route.to
                ) &&
                candidate.value >= MIN_ADDITIONAL_ROUTE_VALUE
            ) {
                createRoute(candidate)
            }
        }

        // ---------------------------------------------------------
        // PASS 2: Attach castles and economic improvements.
        // ---------------------------------------------------------

        val localLocations = routeEntities.filter { entity ->

            val definition = entityDefinitionRegistry.get(entity.definition)

            definition.key != EntityDefinitionRegistry.KEY_SETTLEMENT &&
                    (
                            definition.category == EntityDefinition.Category.CASTLE ||
                                    definition.category == EntityDefinition.Category.ECONOMIC_PRODUCER
                            )
        }

        localLocations.forEach { location ->

            // Do not give a location multiple direct connections.
            if (hasAnyDirectRoute(location.id)) {
                return@forEach
            }

            // Find its nearest reachable settlement by actual path cost.
            val nearestSettlement = settlements
                .mapNotNull { settlement ->
                    createCandidate(location, settlement)
                }
                .minByOrNull { it.pathCost }

            nearestSettlement?.let {
                createRoute(it)
            }
        }
    }

    private fun routeTravelCostModifier(
        tile: Tile,
        routes: List<Route>
    ): Float {

        val alreadyHasRoute = routes.any { route ->
            route.tiles.any { it.id == tile.id }
        }

        return if (alreadyHasRoute) {
            EXISTING_ROUTE_TILE_COST_MODIFIER
        } else {
            1.0f
        }
    }

    private fun calculateRouteValue(
        a: Entity,
        b: Entity,
        path: Pathfinder.Path
    ): Float? {

        val definitionA = entityDefinitionRegistry.get(a.definition)
        val definitionB = entityDefinitionRegistry.get(b.definition)

        val travelCost = path.cost

        if (travelCost <= 0f || travelCost > MAX_PATH_COST) {
            return null
        }

        val multiplier = connectionTypeMultiplier[
            definitionA.category to definitionB.category
        ] ?: connectionTypeMultiplier[
            definitionB.category to definitionA.category
        ] ?: return null

        val baseA = locationTypeBaseValue[definitionA.key]
            ?: return null

        val baseB = locationTypeBaseValue[definitionB.key]
            ?: return null

        // Placeholder until location development tiers are implemented.
        val tierMultiplierA = 1.0f
        val tierMultiplierB = 1.0f

        val importanceA = baseA * tierMultiplierA
        val importanceB = baseB * tierMultiplierB

        return ((importanceA + importanceB) * multiplier) / travelCost
    }
}
