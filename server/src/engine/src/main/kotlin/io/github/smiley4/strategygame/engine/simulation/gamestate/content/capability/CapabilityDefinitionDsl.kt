package io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import kotlin.reflect.KClass

@DslMarker
annotation class CapabilityDefinitionDsl

fun capabilityDefinition(
    key: CapabilityDefinition.Key,
    block: CapabilityDefinitionScope.() -> Unit,
): CapabilityDefinition = CapabilityDefinition(
    key = key,
    tiers = CapabilityDefinitionScope().apply(block).tiers,
)

@CapabilityDefinitionDsl
class CapabilityDefinitionScope internal constructor() {
    internal val tiers = mutableListOf<CapabilityDefinition.Tier>()

    fun tier(level: Int, block: CapabilityConditionScope.() -> CapabilityDefinition.Condition) {
        tiers += CapabilityDefinition.Tier(level, CapabilityConditionScope().block())
    }
}

@CapabilityDefinitionDsl
class CapabilityConditionScope internal constructor(
    private val conditions: MutableList<CapabilityDefinition.Condition>? = null,
) {
    fun allOf(block: CapabilityConditionScope.() -> Unit): CapabilityDefinition.Condition = add(
        CapabilityDefinition.Condition.AllOf(
            CapabilityConditionScope(mutableListOf()).apply(block).conditions.orEmpty()
        )
    )

    fun anyOf(block: CapabilityConditionScope.() -> Unit): CapabilityDefinition.Condition = add(
        CapabilityDefinition.Condition.AnyOf(
            CapabilityConditionScope(mutableListOf()).apply(block).conditions.orEmpty()
        )
    )

    fun not(block: CapabilityConditionScope.() -> CapabilityDefinition.Condition): CapabilityDefinition.Condition = add(
        CapabilityDefinition.Condition.Not(CapabilityConditionScope(mutableListOf()).block())
    )

    fun thisTile(block: CapabilityTileConditionScope.() -> CapabilityDefinition.TileCondition) = add(
        CapabilityDefinition.LocationCondition.ThisTile(CapabilityTileConditionScope().block())
    )

    fun nearbyTile(
        minDistance: Int = 1,
        maxDistance: Int = 1,
        block: CapabilityTileConditionScope.() -> CapabilityDefinition.TileCondition,
    ) = add(
        CapabilityDefinition.LocationCondition.NearbyTile(
            CapabilityTileConditionScope().block(),
            minDistance,
            maxDistance,
        )
    )

    fun thisEntity(block: CapabilityEntityConditionScope.() -> CapabilityDefinition.EntityCondition) = add(
        CapabilityDefinition.LocationCondition.ThisEntity(CapabilityEntityConditionScope().block())
    )

    fun nearbyEntity(
        minDistance: Int = 1,
        maxDistance: Int = 1,
        block: CapabilityEntityConditionScope.() -> CapabilityDefinition.EntityCondition,
    ) = add(
        CapabilityDefinition.LocationCondition.NearbyEntity(
            CapabilityEntityConditionScope().block(),
            minDistance,
            maxDistance,
        )
    )

    private fun <T : CapabilityDefinition.Condition> add(condition: T): T {
        conditions?.add(condition)
        return condition
    }
}

@CapabilityDefinitionDsl
class CapabilityTileConditionScope internal constructor() {
    fun biome(value: Tile.Biome) = CapabilityDefinition.TileCondition.Biome(value)
    fun elevation(value: Tile.Elevation) = CapabilityDefinition.TileCondition.Elevation(value)
    fun feature(value: Tile.Feature) = CapabilityDefinition.TileCondition.Feature(value)
    fun hasResource(type: Tile.Resource, minimumAmount: Float = 0f) =
        CapabilityDefinition.TileCondition.HasResource(type, minimumAmount)
    fun neutral() = CapabilityDefinition.TileCondition.OwnerIs(CapabilityDefinition.RealmSelector.Neutral)
    fun ownedByEntity() =
        CapabilityDefinition.TileCondition.OwnerIs(CapabilityDefinition.RealmSelector.CurrentEntity)
}

@CapabilityDefinitionDsl
class CapabilityEntityConditionScope internal constructor() {
    fun any() = CapabilityDefinition.EntityCondition.Any
    fun fromDefinition(key: EntityDefinition.Key) = CapabilityDefinition.EntityCondition.FromDefinition(key)
    fun hasComponent(type: KClass<out EntityComponent>) =
        CapabilityDefinition.EntityCondition.HasComponent(type)
}
