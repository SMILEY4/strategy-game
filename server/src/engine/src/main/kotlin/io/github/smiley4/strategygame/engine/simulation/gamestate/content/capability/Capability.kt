package io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.simulation.turn.tools.CapabilityEvaluator

@JvmInline
value class CapabilityKey(val value: String)

data class CapabilityGrant(
    val key: CapabilityKey,
    val tier: Int,
)

data class CapabilityDefinition(
    val key: CapabilityKey,
    val maximumTier: Int,
    val aggregation: Aggregation = Aggregation.STRONGEST,
    val requirements: List<Requirement> = emptyList(),
) {

    enum class Aggregation {
        STRONGEST,
        ADDITIVE,
    }

    sealed interface Requirement {
        fun matches(
            game: GameStateContext,
            entity: Entity,
            evaluator: CapabilityEvaluator,
            visited: Set<Entity.Id>,
        ): Boolean

        data class Terrain(val biome: Tile.Biome) : Requirement {
            override fun matches(
                game: GameStateContext,
                entity: Entity,
                evaluator: CapabilityEvaluator,
                visited: Set<Entity.Id>,
            ): Boolean = game.tiles.firstOrNull { it.id == entity.position.id }?.world?.biome == biome
        }

    }
}
