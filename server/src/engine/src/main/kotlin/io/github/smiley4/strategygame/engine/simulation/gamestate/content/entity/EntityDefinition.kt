package io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity

/** Immutable content data. This shape is deliberately serializable/config-friendly. */
data class EntityDefinition(
    val key: Key,
    val components: List<EntityComponentDefinition> = emptyList(),
    val construction: EntityConstructionDefinition? = null,
) {

    @JvmInline
    value class Key(val value: String)

}
