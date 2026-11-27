package io.github.smiley4.strategygame.engine.simulation.gamestate.content

class EntityDefinitionRegistry {

    companion object {
        val KEY_MAP_PROJECT = EntityDefinition.Key("map-project")
        val KEY_SETTLEMENT = EntityDefinition.Key("settlement")
        val KEY_CASTLE = EntityDefinition.Key("castle")
        val KEY_MINE = EntityDefinition.Key("mine")
        val KEY_QUARRY = EntityDefinition.Key("quarry")
        val KEY_FARMSTEAD = EntityDefinition.Key("farmstead")

    }

    private val definitions = listOf<EntityDefinition>(
        EntityDefinition.MapProject(
            key = KEY_MAP_PROJECT,
            duration = 2,
        )
    )

    fun get(key: EntityDefinition.Key): EntityDefinition {
        return definitions.first { it.key == key }
    }

    fun getOrNull(key: EntityDefinition.Key): EntityDefinition? {
        return definitions.find { it.key == key }
    }

}