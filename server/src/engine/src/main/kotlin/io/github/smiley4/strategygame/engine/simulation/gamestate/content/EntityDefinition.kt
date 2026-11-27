package io.github.smiley4.strategygame.engine.simulation.gamestate.content

sealed class EntityDefinition(
    val key: Key
) {

    @JvmInline
    value class Key(val key: String)

    class MapProject(
        key: Key,
        val duration: Int
    ) : EntityDefinition(key)

}