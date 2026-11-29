package io.github.smiley4.strategygame.engine.simulation.turn.tools

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityKey
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.shared.values.UserId

class CapabilityEvaluator(
    private val capabilities: CapabilityRegistry,
    private val entityDefinitions: EntityDefinitionRegistry,
) {

    fun evaluate(game: GameStateContext, entity: Entity): Map<CapabilityKey, Int> =
        evaluate(game, entity, emptySet())

    internal fun evaluate(
        game: GameStateContext,
        entity: Entity,
        visited: Set<Entity.Id>,
    ): Map<CapabilityKey, Int> {
        if (entity.id in visited) return emptyMap()

        val definition = entityDefinitions.getOrNull(entity.definition)
        val local = definition?.capabilities.orEmpty()
            .groupBy { it.key }
            .mapValues { (key, grants) -> aggregate(key, grants.map { it.tier }) }
            .toMutableMap()

        game.routes
            .filter { it.to == entity.id }
            .mapNotNull { route -> game.entities.firstOrNull { it.id == route.from } }
            .flatMap { source -> evaluate(game, source, visited + entity.id).entries }
            .forEach { (key, tier) ->
                val sharedTier = (tier - 1).coerceAtLeast(0)
                if (sharedTier > 0) {
                    local[key] = aggregate(key, listOfNotNull(local[key], sharedTier))
                }
            }

        return local.mapValues { (key, tier) ->
            val definitionForCapability = capabilities.get(key)
            if (definitionForCapability.requirements.all { it.matches(game, entity, this, visited + entity.id) }) {
                tier.coerceAtMost(definitionForCapability.maximumTier)
            } else {
                0
            }
        }.filterValues { it > 0 }
    }

    fun hasForPlayer(
        game: GameStateContext,
        player: UserId,
        key: CapabilityKey,
        minimumTier: Int,
    ): Boolean = game.realms
        .firstOrNull { it.user == player }
        ?.let { realm ->
            game.entities
                .filter { it.owner == realm.id }
                .any { evaluate(game, it)[key].orZero() >= minimumTier }
        } == true

    private fun aggregate(key: CapabilityKey, values: Collection<Int>): Int {
        val definition = capabilities.get(key)
        return when (definition.aggregation) {
            CapabilityDefinition.Aggregation.STRONGEST -> values.maxOrNull() ?: 0
            CapabilityDefinition.Aggregation.ADDITIVE -> values.sum()
        }
    }
}

private fun Int?.orZero(): Int = this ?: 0
