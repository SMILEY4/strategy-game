package io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile

class EntityDefinitionRegistry {

    companion object {
        val KEY_CONSTRUCTION_PROJECT = EntityDefinition.Key("construction-project")
        val KEY_SETTLEMENT = EntityDefinition.Key("settlement")
        val KEY_CASTLE = EntityDefinition.Key("castle")
        val KEY_MINE = EntityDefinition.Key("mine")
        val KEY_QUARRY = EntityDefinition.Key("quarry")
        val KEY_FARMSTEAD = EntityDefinition.Key("farmstead")
    }

    private val definitions = listOf(
        EntityDefinition(
            key = KEY_SETTLEMENT,
            components = listOf(
                EntityComponentDefinition.Control(1f),
                EntityComponentDefinition.Capabilities(
                    setOf(
                        CapabilityDefinitionRegistry.AGRICULTURE,
                        CapabilityDefinitionRegistry.ANIMAL_HUSBANDRY,
                        CapabilityDefinitionRegistry.FORESTRY,
                        CapabilityDefinitionRegistry.FISHING,
                        CapabilityDefinitionRegistry.MINING,
                        CapabilityDefinitionRegistry.QUARRYING,
                        CapabilityDefinitionRegistry.METALWORKING,
                        CapabilityDefinitionRegistry.WOODWORKING,
                        CapabilityDefinitionRegistry.MASONRY,
                        CapabilityDefinitionRegistry.TEXTILE_PRODUCTION,
                        CapabilityDefinitionRegistry.COMMERCE,
                        CapabilityDefinitionRegistry.ADMINISTRATION,
                        CapabilityDefinitionRegistry.MILITARY_ORGANIZATION,
                    )
                ),
            ),
            construction = entityConstruction(requiredTurns = 3) {
                allOf {
                    thisTile { terrain(Tile.Terrain.GRASSLAND) }
                    anyOf {
                        thisTile { elevation(Tile.Elevation.FLAT) }
                        thisTile { elevation(Tile.Elevation.HILLS) }
                    }
                    not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                    not { nearbyEntity(minDistance = 0, maxDistance = 2) { fromDefinition(KEY_SETTLEMENT) } }
                    anyOf {
                        allOf {
                            thisTile { neutral() }
                            thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                        }
                        thisTile { ownedByCurrentPlayer() }
                    }
                }
            },
        ),
        EntityDefinition(
            key = KEY_CASTLE,
            construction = entityConstruction(requiredTurns = 4) {
                allOf {
                    thisTile { terrain(Tile.Terrain.GRASSLAND) }
                    not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                    anyOf {
                        allOf {
                            thisTile { neutral() }
                            thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                        }
                        thisTile { ownedByCurrentPlayer() }
                    }
                }
            },
        ),
        EntityDefinition(
            key = KEY_MINE,
            construction = entityConstruction(requiredTurns = 2) {
                allOf {
                    thisTile { hasResource(Tile.Resource.METAL) }
                    not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                    anyOf {
                        allOf {
                            thisTile { neutral() }
                            thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                        }
                        thisTile { ownedByCurrentPlayer() }
                    }
                }
            },
        ),
        EntityDefinition(
            key = KEY_QUARRY,
            construction = entityConstruction(requiredTurns = 2) {
                allOf {
                    thisTile { hasResource(Tile.Resource.STONE) }
                    not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                    anyOf {
                        allOf {
                            thisTile { neutral() }
                            thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                        }
                        thisTile { ownedByCurrentPlayer() }
                    }
                }
            },
        ),
        EntityDefinition(
            key = KEY_FARMSTEAD,
            construction = entityConstruction(requiredTurns = 2) {
                allOf {
                    thisTile { terrain(Tile.Terrain.GRASSLAND) }
                    not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                    anyOf {
                        allOf {
                            thisTile { neutral() }
                            thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                        }
                        thisTile { ownedByCurrentPlayer() }
                    }
                }
            },
        ),
    )

    fun get(key: EntityDefinition.Key): EntityDefinition =
        getOrNull(key) ?: error("Could not find entity definition '$key'")

    fun getOrNull(key: EntityDefinition.Key): EntityDefinition? = definitions.find { it.key == key }
}
