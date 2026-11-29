package io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import kotlin.reflect.KClass

@DslMarker
annotation class EntityDefinitionDsl

fun entityConstruction(
    requiredTurns: Int,
    requiredCapabilities: List<EntityConstructionDefinition.CapabilityRequirement> = emptyList(),
    block: ConditionScope.() -> EntityConstructionDefinition.Condition,
): EntityConstructionDefinition {
    return EntityConstructionDefinition(
        requiredTurns = requiredTurns,
        requiredCapabilities = requiredCapabilities,
        condition = ConditionScope().block()
    )
}


@EntityDefinitionDsl
class ConditionScope internal constructor(
    private val conditions: MutableList<EntityConstructionDefinition.Condition>? = null,
) {

    fun allOf(block: ConditionScope.() -> Unit): EntityConstructionDefinition.Condition = add(
        EntityConstructionDefinition.Condition.AllOf(
            ConditionScope(mutableListOf()).apply(block).conditions.orEmpty()
        )
    )

    fun anyOf(block: ConditionScope.() -> Unit): EntityConstructionDefinition.Condition = add(
        EntityConstructionDefinition.Condition.AnyOf(
            ConditionScope(mutableListOf()).apply(block).conditions.orEmpty()
        )
    )

    fun not(block: ConditionScope.() -> EntityConstructionDefinition.Condition): EntityConstructionDefinition.Condition {
        val nested = ConditionScope(mutableListOf())
        return add(EntityConstructionDefinition.Condition.Not(nested.block()))
    }

    fun thisTile(
        block: TileConditionScope.() -> EntityConstructionDefinition.TileCondition
    ): EntityConstructionDefinition.LocationCondition =
        add(EntityConstructionDefinition.LocationCondition.ThisTile(TileConditionScope().block()))

    fun nearbyTile(
        minDistance: Int = 1,
        maxDistance: Int = 1,
        block: TileConditionScope.() -> EntityConstructionDefinition.TileCondition,
    ): EntityConstructionDefinition.LocationCondition =
        add(EntityConstructionDefinition.LocationCondition.NearbyTile(TileConditionScope().block(), minDistance, maxDistance))

    fun nearbyEntity(
        minDistance: Int = 1,
        maxDistance: Int = 1,
        block: EntityConditionScope.() -> EntityConstructionDefinition.EntityCondition,
    ): EntityConstructionDefinition.LocationCondition =
        add(EntityConstructionDefinition.LocationCondition.NearbyEntity(EntityConditionScope().block(), minDistance, maxDistance))

    private fun <T : EntityConstructionDefinition.Condition> add(condition: T): T {
        conditions?.add(condition)
        return condition
    }
}


@EntityDefinitionDsl
class TileConditionScope internal constructor() {

    fun biome(value: Tile.Biome): EntityConstructionDefinition.TileCondition =
        EntityConstructionDefinition.TileCondition.Biome(value)

    fun elevation(value: Tile.Elevation): EntityConstructionDefinition.TileCondition =
        EntityConstructionDefinition.TileCondition.Elevation(value)

    fun feature(value: Tile.Feature): EntityConstructionDefinition.TileCondition =
        EntityConstructionDefinition.TileCondition.Feature(value)

    fun hasResource(type: Tile.Resource, minimumAmount: Float = 0f): EntityConstructionDefinition.TileCondition =
        EntityConstructionDefinition.TileCondition.HasResource(type, minimumAmount)

    fun ownerIs(realm: EntityConstructionDefinition.RealmSelector): EntityConstructionDefinition.TileCondition =
        EntityConstructionDefinition.TileCondition.OwnerIs(realm)

    fun controlledBy(
        realm: EntityConstructionDefinition.RealmSelector,
        minimumAmount: Float = 0f
    ): EntityConstructionDefinition.TileCondition =
        EntityConstructionDefinition.TileCondition.ControlledBy(realm, minimumAmount)

    fun neutral(): EntityConstructionDefinition.TileCondition =
        ownerIs(EntityConstructionDefinition.RealmSelector.Neutral)

    fun ownedByCurrentPlayer(): EntityConstructionDefinition.TileCondition =
        ownerIs(EntityConstructionDefinition.RealmSelector.CurrentPlayer)

    fun controlledByCurrentPlayer(minimumAmount: Float = 0f): EntityConstructionDefinition.TileCondition =
        controlledBy(EntityConstructionDefinition.RealmSelector.CurrentPlayer, minimumAmount)
}


@EntityDefinitionDsl
class EntityConditionScope internal constructor() {

    fun any(): EntityConstructionDefinition.EntityCondition =
        EntityConstructionDefinition.EntityCondition.Any

    fun fromDefinition(key: EntityDefinition.Key): EntityConstructionDefinition.EntityCondition =
        EntityConstructionDefinition.EntityCondition.FromDefinition(key)

    fun hasComponent(type: KClass<out EntityComponent>): EntityConstructionDefinition.EntityCondition =
        EntityConstructionDefinition.EntityCondition.HasComponent(type)

    inline fun <reified T : EntityComponent> hasComponent(): EntityConstructionDefinition.EntityCondition =
        hasComponent(T::class)

    fun ownedByCurrentPlayer(): EntityConstructionDefinition.EntityCondition =
        EntityConstructionDefinition.EntityCondition.OwnedByCurrentPlayer

    fun ownedBy(realm: Realm.Id): EntityConstructionDefinition.EntityCondition =
        EntityConstructionDefinition.EntityCondition.OwnedBy(realm)
}
