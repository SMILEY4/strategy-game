package io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability

import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.distance
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import kotlin.reflect.KClass


data class CapabilityDefinition(
    val key: Key,
    val tiers: List<Tier>,
) {

    @JvmInline
    value class Key(val value: String)

    data class Tier(val level: Int, val condition: Condition)

    sealed interface Condition {

        fun matches(context: MatchContext): Boolean

        data class AllOf(val conditions: Collection<Condition>) : Condition {
            override fun matches(context: MatchContext): Boolean = conditions.all { it.matches(context) }
        }

        data class AnyOf(val conditions: Collection<Condition>) : Condition {
            override fun matches(context: MatchContext): Boolean = conditions.any { it.matches(context) }
        }

        data class Not(val condition: Condition) : Condition {
            override fun matches(context: MatchContext): Boolean = !condition.matches(context)
        }
    }

    sealed interface LocationCondition : Condition {

        data class NearbyTile(
            val condition: TileCondition,
            val minDistance: Int,
            val maxDistance: Int,
        ) : LocationCondition {
            override fun matches(context: MatchContext): Boolean = context.game.tiles.any { tile ->
                tile.position.distance(context.entity.position.position) in minDistance..maxDistance &&
                    condition.matches(context.withTile(tile))
            }
        }

        data class ThisTile(val condition: TileCondition) : LocationCondition {
            override fun matches(context: MatchContext): Boolean =
                context.tile?.let { condition.matches(context.withTile(it)) } ?: false
        }

        data class NearbyEntity(
            val condition: EntityCondition,
            val minDistance: Int,
            val maxDistance: Int,
        ) : LocationCondition {
            override fun matches(context: MatchContext): Boolean = context.game.entities.any { entity ->
                entity.position.position.distance(context.entity.position.position) in minDistance..maxDistance &&
                    condition.matches(context.withEntity(entity))
            }
        }

        data class ThisEntity(val condition: EntityCondition) : LocationCondition {
            override fun matches(context: MatchContext): Boolean = condition.matches(context.withEntity(context.entity))
        }

    }

    sealed interface TileCondition : Condition {

        data class Biome(val value: Tile.Biome) : TileCondition {
            override fun matches(context: MatchContext): Boolean = context.tile?.world?.biome == value
        }

        data class Elevation(val value: Tile.Elevation) : TileCondition {
            override fun matches(context: MatchContext): Boolean = context.tile?.world?.elevation == value
        }

        data class Feature(val value: Tile.Feature) : TileCondition {
            override fun matches(context: MatchContext): Boolean = context.tile?.world?.feature == value
        }

        data class HasResource(val type: Tile.Resource, val minimumAmount: Float = 0f) : TileCondition {
            override fun matches(context: MatchContext): Boolean = context.tile?.world?.resources?.any {
                it.type == type && it.amount >= minimumAmount && it.amount > 0f
            } ?: false
        }

        data class OwnerIs(val realm: RealmSelector) : TileCondition {
            override fun matches(context: MatchContext): Boolean {
                val owner = context.tile?.political?.ownerRealm
                return when (realm) {
                    RealmSelector.Neutral -> owner == null
                    RealmSelector.CurrentEntity -> owner == context.entity.owner
                    is RealmSelector.Specific -> owner == realm.id
                }
            }
        }

    }

    sealed interface EntityCondition : Condition {

        data object Any : EntityCondition {
            override fun matches(context: MatchContext): Boolean = context.entityMatch != null
        }

        data class FromDefinition(val key: EntityDefinition.Key) : EntityCondition {
            override fun matches(context: MatchContext): Boolean = context.entityMatch?.definition == key
        }

        data class HasComponent(val type: KClass<out EntityComponent>) : EntityCondition {
            override fun matches(context: MatchContext): Boolean =
                context.entityMatch?.components?.any { type.isInstance(it) } == true
        }
    }

    sealed interface RealmSelector {
        data object Neutral : RealmSelector
        data object CurrentEntity : RealmSelector
        data class Specific(val id: Realm.Id) : RealmSelector
    }

    data class MatchContext(
        val game: GameStateContext,
        val entity: Entity,
        val entityCapabilities: Map<Key, Int>,
        val tile: Tile? = null,
        val entityMatch: Entity? = null,
    ) {
        fun withTile(tile: Tile): MatchContext = copy(tile = tile, entityMatch = null)
        fun withEntity(entity: Entity): MatchContext = copy(tile = null, entityMatch = entity)
    }
}
