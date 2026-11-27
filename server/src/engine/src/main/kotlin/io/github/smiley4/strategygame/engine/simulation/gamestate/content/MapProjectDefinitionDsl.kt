package io.github.smiley4.strategygame.engine.simulation.gamestate.content

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import kotlin.reflect.KClass

@DslMarker
annotation class MapProjectDsl

fun mapProjectDefinition(
    key: MapProjectDefinition.Key,
    result: EntityDefinition.Key,
    block: ConditionScope.() -> MapProjectDefinition.Condition,
): MapProjectDefinition {
    return MapProjectDefinition(key, ConditionScope().block(), result)
}

@MapProjectDsl
class ConditionScope internal constructor(
    private val conditions: MutableList<MapProjectDefinition.Condition>? = null,
) {

    fun allOf(block: ConditionScope.() -> Unit): MapProjectDefinition.Condition {
        return add(
            MapProjectDefinition.Condition.AllOf(
                ConditionScope(mutableListOf()).apply(block).conditions.orEmpty()
            )
        )
    }

    fun anyOf(block: ConditionScope.() -> Unit): MapProjectDefinition.Condition {
        return add(
            MapProjectDefinition.Condition.AnyOf(
                ConditionScope(mutableListOf()).apply(block).conditions.orEmpty()
            )
        )
    }

    fun not(block: ConditionScope.() -> MapProjectDefinition.Condition): MapProjectDefinition.Condition {
        val nested = ConditionScope(mutableListOf())
        return add(MapProjectDefinition.Condition.Not(nested.block()))
    }

    fun thisTile(block: TileConditionScope.() -> MapProjectDefinition.TileCondition): MapProjectDefinition.LocationCondition {
        return add(
            MapProjectDefinition.LocationCondition.ThisTile(
                TileConditionScope().block()
            )
        )
    }

    fun nearbyTile(
        minDistance: Int = 1,
        maxDistance: Int = 1,
        block: TileConditionScope.() -> MapProjectDefinition.TileCondition,
    ): MapProjectDefinition.LocationCondition {
        return add(
            MapProjectDefinition.LocationCondition.NearbyTile(
                condition = TileConditionScope().block(),
                minDistance = minDistance,
                maxDistance = maxDistance,
            )
        )
    }

    fun nearbyEntity(
        minDistance: Int = 1,
        maxDistance: Int = 1,
        block: EntityConditionScope.() -> MapProjectDefinition.EntityCondition,
    ): MapProjectDefinition.LocationCondition {
        return add(
            MapProjectDefinition.LocationCondition.NearbyEntity(
                condition = EntityConditionScope().block(),
                minDistance = minDistance,
                maxDistance = maxDistance,
            )
        )
    }

    private fun <T : MapProjectDefinition.Condition> add(condition: T): T {
        conditions?.add(condition)
        return condition
    }
}

@MapProjectDsl
class TileConditionScope internal constructor() {

    fun biome(value: Tile.Biome): MapProjectDefinition.TileCondition =
        MapProjectDefinition.TileCondition.Biome(value)

    fun elevation(value: Tile.Elevation): MapProjectDefinition.TileCondition =
        MapProjectDefinition.TileCondition.Elevation(value)

    fun feature(value: Tile.Feature): MapProjectDefinition.TileCondition =
        MapProjectDefinition.TileCondition.Feature(value)

    fun hasResource(
        type: Tile.Resource,
        minimumAmount: Float = 0f,
    ): MapProjectDefinition.TileCondition =
        MapProjectDefinition.TileCondition.HasResource(type, minimumAmount)

    fun ownerIs(realm: MapProjectDefinition.RealmSelector): MapProjectDefinition.TileCondition =
        MapProjectDefinition.TileCondition.OwnerIs(realm)

    fun controlledBy(
        realm: MapProjectDefinition.RealmSelector,
        minimumAmount: Float = 0f,
    ): MapProjectDefinition.TileCondition =
        MapProjectDefinition.TileCondition.ControlledBy(realm, minimumAmount)

    fun neutral(): MapProjectDefinition.TileCondition = ownerIs(MapProjectDefinition.RealmSelector.Neutral)

    fun ownedByCurrentPlayer(): MapProjectDefinition.TileCondition =
        ownerIs(MapProjectDefinition.RealmSelector.CurrentPlayer)

    fun controlledByCurrentPlayer(minimumAmount: Float = 0f): MapProjectDefinition.TileCondition =
        controlledBy(MapProjectDefinition.RealmSelector.CurrentPlayer, minimumAmount)
}

@MapProjectDsl
class EntityConditionScope internal constructor() {

    fun any(): MapProjectDefinition.EntityCondition = MapProjectDefinition.EntityCondition.Any

    fun fromDefinition(key: MapProjectDefinition.Key): MapProjectDefinition.EntityCondition =
        MapProjectDefinition.EntityCondition.FromDefinition(key)

    fun hasComponent(type: KClass<out EntityComponent>): MapProjectDefinition.EntityCondition =
        MapProjectDefinition.EntityCondition.HasComponent(type)

    inline fun <reified T : EntityComponent> hasComponent(): MapProjectDefinition.EntityCondition =
        hasComponent(T::class)

    fun ownedByCurrentPlayer(): MapProjectDefinition.EntityCondition =
        MapProjectDefinition.EntityCondition.OwnedByCurrentPlayer

    fun ownedBy(realm: Realm.Id): MapProjectDefinition.EntityCondition =
        MapProjectDefinition.EntityCondition.OwnedBy(realm)
}
