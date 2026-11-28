package io.github.smiley4.strategygame.engine.simulation.gamestate.content

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import kotlin.reflect.KClass

@DslMarker
annotation class EntityDefinitionDsl

fun entityConstruction(
    work: Int,
    block: ConditionScope.() -> EntityDefinition.Condition,
): EntityDefinition.Construction = EntityDefinition.Construction(work = work, condition = ConditionScope().block())

@EntityDefinitionDsl
class ConditionScope internal constructor(
    private val conditions: MutableList<EntityDefinition.Condition>? = null,
) {
    fun allOf(block: ConditionScope.() -> Unit): EntityDefinition.Condition = add(
        EntityDefinition.Condition.AllOf(
            ConditionScope(mutableListOf()).apply(block).conditions.orEmpty()
        )
    )

    fun anyOf(block: ConditionScope.() -> Unit): EntityDefinition.Condition = add(
        EntityDefinition.Condition.AnyOf(
            ConditionScope(mutableListOf()).apply(block).conditions.orEmpty()
        )
    )

    fun not(block: ConditionScope.() -> EntityDefinition.Condition): EntityDefinition.Condition {
        val nested = ConditionScope(mutableListOf())
        return add(EntityDefinition.Condition.Not(nested.block()))
    }

    fun thisTile(block: TileConditionScope.() -> EntityDefinition.TileCondition): EntityDefinition.LocationCondition = add(
        EntityDefinition.LocationCondition.ThisTile(TileConditionScope().block())
    )

    fun nearbyTile(
        minDistance: Int = 1,
        maxDistance: Int = 1,
        block: TileConditionScope.() -> EntityDefinition.TileCondition,
    ): EntityDefinition.LocationCondition = add(
        EntityDefinition.LocationCondition.NearbyTile(TileConditionScope().block(), minDistance, maxDistance)
    )

    fun nearbyEntity(
        minDistance: Int = 1,
        maxDistance: Int = 1,
        block: EntityConditionScope.() -> EntityDefinition.EntityCondition,
    ): EntityDefinition.LocationCondition = add(
        EntityDefinition.LocationCondition.NearbyEntity(EntityConditionScope().block(), minDistance, maxDistance)
    )

    private fun <T : EntityDefinition.Condition> add(condition: T): T {
        conditions?.add(condition)
        return condition
    }
}

@EntityDefinitionDsl
class TileConditionScope internal constructor() {
    fun biome(value: Tile.Biome): EntityDefinition.TileCondition = EntityDefinition.TileCondition.Biome(value)
    fun elevation(value: Tile.Elevation): EntityDefinition.TileCondition = EntityDefinition.TileCondition.Elevation(value)
    fun feature(value: Tile.Feature): EntityDefinition.TileCondition = EntityDefinition.TileCondition.Feature(value)
    fun hasResource(type: Tile.Resource, minimumAmount: Float = 0f): EntityDefinition.TileCondition =
        EntityDefinition.TileCondition.HasResource(type, minimumAmount)
    fun ownerIs(realm: EntityDefinition.RealmSelector): EntityDefinition.TileCondition =
        EntityDefinition.TileCondition.OwnerIs(realm)
    fun controlledBy(realm: EntityDefinition.RealmSelector, minimumAmount: Float = 0f): EntityDefinition.TileCondition =
        EntityDefinition.TileCondition.ControlledBy(realm, minimumAmount)
    fun neutral(): EntityDefinition.TileCondition = ownerIs(EntityDefinition.RealmSelector.Neutral)
    fun ownedByCurrentPlayer(): EntityDefinition.TileCondition = ownerIs(EntityDefinition.RealmSelector.CurrentPlayer)
    fun controlledByCurrentPlayer(minimumAmount: Float = 0f): EntityDefinition.TileCondition =
        controlledBy(EntityDefinition.RealmSelector.CurrentPlayer, minimumAmount)
}

@EntityDefinitionDsl
class EntityConditionScope internal constructor() {
    fun any(): EntityDefinition.EntityCondition = EntityDefinition.EntityCondition.Any
    fun fromDefinition(key: EntityDefinition.Key): EntityDefinition.EntityCondition =
        EntityDefinition.EntityCondition.FromDefinition(key)
    fun hasComponent(type: KClass<out EntityComponent>): EntityDefinition.EntityCondition =
        EntityDefinition.EntityCondition.HasComponent(type)
    inline fun <reified T : EntityComponent> hasComponent(): EntityDefinition.EntityCondition = hasComponent(T::class)
    fun ownedByCurrentPlayer(): EntityDefinition.EntityCondition = EntityDefinition.EntityCondition.OwnedByCurrentPlayer
    fun ownedBy(realm: Realm.Id): EntityDefinition.EntityCondition = EntityDefinition.EntityCondition.OwnedBy(realm)
}
