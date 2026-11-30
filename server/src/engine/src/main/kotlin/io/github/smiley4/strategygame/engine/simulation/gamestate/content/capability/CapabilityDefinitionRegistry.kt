package io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile

class CapabilityDefinitionRegistry {

    companion object {
        val AGRICULTURE = CapabilityDefinition.Key("agriculture")
    }

    private val definitions = listOf(
        capabilityDefinition(AGRICULTURE) {
            tier(1) {
                thisTile { terrain(Tile.Terrain.GRASSLAND) }
            }
            tier(2) {
                allOf {
                    thisTile { terrain(Tile.Terrain.GRASSLAND) }
                    thisEntity { fromDefinition(EntityDefinitionRegistry.KEY_SETTLEMENT) }
                }
            }
        },
    )

    fun get(key: CapabilityDefinition.Key): CapabilityDefinition =
        definitions.firstOrNull { it.key == key } ?: error("Unknown capability '$key'")

    fun all(): List<CapabilityDefinition> = definitions
}
