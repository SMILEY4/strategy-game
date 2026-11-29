package io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile

class CapabilityRegistry {

    companion object {
        val AGRICULTURE = CapabilityKey("agriculture")
    }

    private val definitions = listOf(
        CapabilityDefinition(
            key = AGRICULTURE,
            maximumTier = 2,
            requirements = listOf(
                CapabilityDefinition.Requirement.Terrain(Tile.Biome.GRASSLAND),
            ),
        ),
    )

    fun get(key: CapabilityKey): CapabilityDefinition =
        definitions.firstOrNull { it.key == key } ?: error("Unknown capability '$key'")

    fun all(): List<CapabilityDefinition> = definitions
}
