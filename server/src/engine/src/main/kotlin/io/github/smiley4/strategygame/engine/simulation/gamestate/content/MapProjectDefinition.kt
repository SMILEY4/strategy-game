package io.github.smiley4.strategygame.engine.simulation.gamestate.content

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import kotlin.reflect.KClass

data class MapProjectDefinition(
    val key: Key,
    val condition: Condition,
) {

    @JvmInline
    value class Key(val key: String)


    sealed interface Condition {
        data class AllOf<C : Condition>(val conditions: Collection<C>) : Condition

        data class AnyOf<C : Condition>(val conditions: Collection<C>) : Condition

        data class Not<C : Condition>(val condition: C) : Condition
    }

    sealed interface LocationCondition : Condition {

        data class NearbyTile(
            val condition: TileCondition,
            val minDistance: Int,
            val maxDistance: Int,
        ) : LocationCondition

        data class ThisTile(val condition: TileCondition, ) : LocationCondition

        data class NearbyEntity(
            val condition: EntityCondition,
            val minDistance: Int,
            val maxDistance: Int,
        ) : LocationCondition

    }

    sealed interface TileCondition : Condition {

        data class Biome(val value: Tile.Biome) : TileCondition

        data class Elevation(val value: Tile.Elevation) : TileCondition

        data class Feature(val value: Tile.Feature) : TileCondition

        data class HasResource(
            val type: Tile.Resource,
            val minimumAmount: Float,
        ) : TileCondition

        data class OwnerIs(val realm: RealmSelector) : TileCondition

        data class ControlledBy(
            val realm: RealmSelector,
            val minimumAmount: Float,
        ) : TileCondition
    }

    sealed interface EntityCondition : Condition {

        data object Any : EntityCondition

        data class FromDefinition(val key: MapProjectDefinition.Key) : EntityCondition

        data class HasComponent(val type: KClass<out EntityComponent>) : EntityCondition

        data object OwnedByCurrentPlayer : EntityCondition

        data class OwnedBy(val realm: Realm.Id) : EntityCondition
    }

    sealed interface RealmSelector {
        data object CurrentPlayer : RealmSelector
        data object Neutral : RealmSelector
        data class Specific(val id: Realm.Id) : RealmSelector
    }

}
