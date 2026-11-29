package io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinition

/** Immutable content data. This shape is deliberately serializable/config-friendly. */
data class EntityDefinition(
    val key: Key,
    val components: List<EntityComponentDefinition> = emptyList(),
    val capabilities: Set<CapabilityDefinition.Key> = emptySet(),
    val construction: EntityConstructionDefinition? = null,
) {

    @JvmInline
    value class Key(val value: String)

}
