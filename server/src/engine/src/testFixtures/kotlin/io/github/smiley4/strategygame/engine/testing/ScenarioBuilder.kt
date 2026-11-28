package io.github.smiley4.strategygame.engine.testing

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.Color
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.RealmPhase
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.shared.values.GameId
import io.github.smiley4.strategygame.shared.values.UserId

class ScenarioBuilder {

    private val players = linkedMapOf<String, UserId>()
    private val realmBuilders = linkedMapOf<String, RealmBuilder>()
    private val tileBuilders = linkedMapOf<String, TileBuilder>()
    private val entityBuilders = linkedMapOf<String, EntityBuilder>()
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

    fun turn(value: Int) {
        require(value >= 0) { "Turn must not be negative" }
        turn = value
    }

    internal fun build(): Scenario {
        val userIds = players.toMap()
        val realms = realmBuilders.mapValues { (_, builder) -> builder.build(userIds, nextId++) }
        val tiles = tileBuilders.mapValues { (_, builder) -> builder.build(realms) }
        val entities = entityBuilders.mapValues { (_, builder) -> builder.build(realms, tiles, nextId++) }
        val state = GameStateContext(
            id = GameId(),
            turn = turn,
            realms = realms.values.toMutableList(),
            tiles = tiles.values.toMutableList(),
            entities = entities.values.toMutableList(),
            routes = mutableListOf(),
        )
        return Scenario(SimulationTestApplication(), state, userIds, realms, tiles, entities)
    }
}

class RealmBuilder internal constructor(
    private val name: String,
    private val player: String,
    private val color: Color,
    private val phase: RealmPhase,
    private val spawnLocation: HexPosition,
) {
    internal fun build(players: Map<String, UserId>, id: Int): Realm = Realm(
        id = Realm.Id(id),
        user = players[player] ?: error("Unknown player '$player' for realm '$name'"),
        color = color,
        phase = phase,
        spawnLocation = spawnLocation,
    )
}

class TileBuilder internal constructor(private val name: String) {
    var position = HexPosition(0, 0)
    var elevation = Tile.Elevation.FLAT
    var biome = Tile.Biome.GRASSLAND
    var feature: Tile.Feature? = null
    var owner: String? = null
    var seed = 0
    var chunk = HexPosition(0, 0)
    val resources = mutableListOf<Tile.ResourceDeposit>()
    val discoveredBy = mutableSetOf<String>()

    fun resource(
        type: Tile.Resource,
        amount: Float,
        maxAmount: Float = amount,
        changeRate: Float = 0f,
        removeOnDeplete: Boolean = false,
    ) {
        resources += Tile.ResourceDeposit(type, amount, maxAmount, changeRate, removeOnDeplete)
    }

    internal fun build(realms: Map<String, Realm>): Tile {
        val ownerRealm = owner?.let { realms[it] ?: error("Unknown realm '$it' for tile '$name'") }
        return Tile(
            id = Tile.Id(position.q * 100_000 + position.r),
            position = position,
            world = Tile.WorldData(elevation, biome, feature, resources.toList()),
            political = Tile.PoliticalData(
                discoveredBy = discoveredBy.map { realms[it]?.id ?: error("Unknown realm '$it'") }.toMutableSet(),
                control = mutableMapOf(),
                ownerRealm = ownerRealm?.id,
                conversion = null,
            ),
            meta = Tile.Metadata(seed, chunk),
        )
    }
}

class EntityBuilder internal constructor(private val name: String) {
    var definition: EntityDefinition.Key = EntityDefinition.Key("test-entity")
    var owner: String? = null
    var position: String? = null
    val components = mutableListOf<EntityComponent>()
    private var construction: EntityComponent.ConstructionProject? = null

    fun constructionProject(result: EntityDefinition.Key, workRemaining: Int, createdName: String? = null) {
        construction = EntityComponent.ConstructionProject(result, workRemaining, createdName)
    }

    fun component(component: EntityComponent) {
        components += component
    }

    internal fun build(
        realms: Map<String, Realm>,
        tiles: Map<String, Tile>,
        id: Int,
    ): Entity {
        val realmName = owner ?: error("Entity '$name' has no owner")
        val tileName = position ?: error("Entity '$name' has no position")
        val allComponents = components + listOfNotNull(construction)
        return Entity(
            id = Entity.Id(id),
            owner = realms[realmName]?.id ?: error("Unknown realm '$realmName' for entity '$name'"),
            position = tiles[tileName]?.ref() ?: error("Unknown tile '$tileName' for entity '$name'"),
            definition = definition,
            components = allComponents,
        )
    }
}
