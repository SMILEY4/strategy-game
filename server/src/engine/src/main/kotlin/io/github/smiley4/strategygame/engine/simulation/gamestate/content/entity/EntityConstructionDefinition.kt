package io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition.Key
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.distance
import io.github.smiley4.strategygame.engine.simulation.turn.tools.CapabilityEvaluator
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityKey
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.shared.values.UserId
import kotlin.reflect.KClass

data class EntityConstructionDefinition(
    val condition: Condition,
    val requiredTurns: Int,
    val requiredCapabilities: List<CapabilityRequirement> = emptyList(),
) {

    fun matches(
        game: GameStateContext,
        location: HexPosition,
        player: UserId,
        capabilityEvaluator: CapabilityEvaluator,
    ): Boolean {
        val tile = game.tiles.firstOrNull { it.position == location } ?: return false
        val context = MatchContext(game = game, location = location, player = player, tile = tile)
        return condition.matches(context) && requiredCapabilities.all {
            capabilityEvaluator.hasForPlayer(game, player, it.key, it.minimumTier)
        }
    }

    data class CapabilityRequirement(val key: CapabilityKey, val minimumTier: Int) {
        init {
            require(minimumTier > 0) { "Capability requirement '$key' must have a positive tier" }
        }
    }

    sealed interface Condition {

        data class AllOf<C : Condition>(val conditions: Collection<C>) : Condition {
            override fun matches(context: MatchContext): Boolean = conditions.all { it.matches(context) }
        }

        data class AnyOf<C : Condition>(val conditions: Collection<C>) : Condition {
            override fun matches(context: MatchContext): Boolean = conditions.any { it.matches(context) }
        }

        data class Not<C : Condition>(val condition: C) : Condition {
            override fun matches(context: MatchContext): Boolean = !condition.matches(context)
        }

        fun matches(context: MatchContext): Boolean
    }

    sealed interface LocationCondition : Condition {

        data class NearbyTile(
            val condition: TileCondition,
            val minDistance: Int,
            val maxDistance: Int,
        ) : LocationCondition {
            override fun matches(context: MatchContext): Boolean = context.game.tiles.any { tile ->
                tile.position.distance(context.location) in minDistance..maxDistance &&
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
                entity.position.position.distance(context.location) in minDistance..maxDistance &&
                        condition.matches(context.withEntity(entity))
            }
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

        data class HasResource(
            val type: Tile.Resource,
            val minimumAmount: Float,
        ) : TileCondition {
            override fun matches(context: MatchContext): Boolean = context.tile?.world?.resources?.any {
                it.type == type && it.amount > 0f && it.amount >= minimumAmount
            } ?: false
        }

        data class OwnerIs(val realm: RealmSelector) : TileCondition {
            override fun matches(context: MatchContext): Boolean {
                val tileOwner = context.tile?.political?.ownerRealm ?: return realm == RealmSelector.Neutral
                return when (realm) {
                    RealmSelector.CurrentPlayer -> tileOwner == context.playerRealm
                    is RealmSelector.Specific -> tileOwner == realm.id
                    RealmSelector.Neutral -> false
                }
            }
        }

        data class ControlledBy(
            val realm: RealmSelector,
            val minimumAmount: Float,
        ) : TileCondition {
            override fun matches(context: MatchContext): Boolean {
                val tile = context.tile ?: return false
                val targetRealm = when (realm) {
                    RealmSelector.CurrentPlayer -> context.playerRealm ?: return false
                    is RealmSelector.Specific -> realm.id
                    RealmSelector.Neutral -> return false
                }
                val amount = tile.political.control.values
                    .filter { it.realm == targetRealm }
                    .sumOf { it.amount.toDouble() }
                return amount > 0.0 && amount >= minimumAmount.toDouble()
            }
        }
    }

    sealed interface EntityCondition : Condition {

        data object Any : EntityCondition {
            override fun matches(context: MatchContext): Boolean = context.entity != null
        }

        data class FromDefinition(val key: Key) : EntityCondition {
            override fun matches(context: MatchContext): Boolean = context.entity?.definition == key
        }

        data class HasComponent(val type: KClass<out EntityComponent>) : EntityCondition {
            override fun matches(context: MatchContext): Boolean =
                context.entity?.components?.any { type.isInstance(it) } == true
        }

        data object OwnedByCurrentPlayer : EntityCondition {
            override fun matches(context: MatchContext): Boolean =
                context.entity?.owner == context.playerRealm && context.playerRealm != null
        }

        data class OwnedBy(val realm: Realm.Id) : EntityCondition {
            override fun matches(context: MatchContext): Boolean = context.entity?.owner == realm
        }
    }

    sealed interface RealmSelector {
        data object CurrentPlayer : RealmSelector
        data object Neutral : RealmSelector
        data class Specific(val id: Realm.Id) : RealmSelector
    }

    data class MatchContext(
        val game: GameStateContext,
        val location: HexPosition,
        val player: UserId,
        val tile: Tile? = null,
        val entity: Entity? = null,
    ) {
        val playerRealm: Realm.Id? get() = game.realms.firstOrNull { it.user == player }?.id

        fun withTile(tile: Tile): MatchContext = copy(tile = tile, entity = null)

        fun withEntity(entity: Entity): MatchContext = copy(entity = entity, tile = null)
    }
}
