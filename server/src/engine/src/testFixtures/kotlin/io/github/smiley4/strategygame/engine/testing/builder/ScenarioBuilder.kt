package io.github.smiley4.strategygame.engine.testing.builder

import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.Color
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Route
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.RealmPhase
import io.github.smiley4.strategygame.engine.testing.Scenario
import io.github.smiley4.strategygame.engine.testing.SimulationTestApplication
import io.github.smiley4.strategygame.shared.values.GameId
import io.github.smiley4.strategygame.shared.values.UserId

class ScenarioBuilder {

    private val players = linkedMapOf<String, UserId>()
    private val realmBuilders = linkedMapOf<String, RealmBuilder>()
    private val tileBuilders = linkedMapOf<String, TileBuilder>()
    private val entityBuilders = linkedMapOf<String, EntityBuilder>()
    private val routeBuilders = mutableListOf<RouteBuilder>()
    private var turn = 0
    private var nextId = 1

    fun player(name: String, id: UserId = UserId()): UserId =
        players.getOrPut(name) { id }

    fun realm(
        name: String,
        player: String,
        color: Color = Color(0u.toUByte(), 0u.toUByte(), 0u.toUByte()),
        phase: RealmPhase = RealmPhase.FOUNDING,
        spawnLocation: HexPosition = HexPosition(0, 0),
    ) {
        realmBuilders[name] = RealmBuilder(name, player, color, phase, spawnLocation)
    }

    fun tile(name: String, block: TileBuilder.() -> Unit = {}) {
        tileBuilders[name] = TileBuilder(name).apply(block)
    }

    fun entity(name: String, block: EntityBuilder.() -> Unit = {}) {
        entityBuilders[name] = EntityBuilder(name).apply(block)
    }

    fun route(block: RouteBuilder.() -> Unit) {
        routeBuilders += RouteBuilder().apply(block)
    }

    fun turn(value: Int) {
        require(value >= 0) { "Turn must not be negative" }
        turn = value
    }

    internal fun build(): Scenario {
        val userIds = players.toMap()
        val realms = realmBuilders.mapValues { (_, builder) -> builder.build(userIds, nextId++) }
        val tiles = tileBuilders.mapValues { (_, builder) -> builder.build(realms) }
        val entities = entityBuilders.mapValues { (_, builder) -> builder.build(realms, tiles, nextId++) }
        val routes = routeBuilders.map { it.build(entities, tiles, nextId++) }
        val state = GameStateContext(
            id = GameId(),
            turn = turn,
            realms = realms.values.toMutableList(),
            tiles = tiles.values.toMutableList(),
            entities = entities.values.toMutableList(),
            routes = routes.toMutableList(),
        )
        return Scenario(SimulationTestApplication(), state, userIds, realms, tiles, entities)
    }
}

class RouteBuilder internal constructor() {
    var from: String? = null
    var to: String? = null
    var cost: Float = 1f
    val path = mutableListOf<String>()

    internal fun build(
        entities: Map<String, io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity>,
        tiles: Map<String, io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile>,
        id: Int,
    ): Route {
        val fromName = from ?: error("Route has no source entity")
        val toName = to ?: error("Route has no target entity")
        return Route(
            id = Route.Id(id),
            from = entities[fromName]?.id ?: error("Unknown source entity '$fromName'"),
            to = entities[toName]?.id ?: error("Unknown target entity '$toName'"),
            tiles = path.map { tiles[it]?.ref() ?: error("Unknown route tile '$it'") },
            travelCost = cost,
        )
    }
}


