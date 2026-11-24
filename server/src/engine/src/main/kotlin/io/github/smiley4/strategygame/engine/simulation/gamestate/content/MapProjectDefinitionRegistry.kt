package io.github.smiley4.strategygame.engine.simulation.gamestate.content

class MapProjectDefinitionRegistry {

    companion object {
        val KEY_SETTLEMENT = MapProjectDefinition.Key("settlement")
        val KEY_MINE = MapProjectDefinition.Key("mine")
        val KEY_CASTLE = MapProjectDefinition.Key("castle")
        val KEY_FARMSTEAD = MapProjectDefinition.Key("farmstead")
    }

    private val definitions = listOf(
        MapProjectDefinition(
            key = KEY_SETTLEMENT
        )
    )

    fun get(key: MapProjectDefinition.Key): MapProjectDefinition {
        return definitions.first { it.key == key }
    }

}