package io.github.smiley4.strategygame.engine.simulation.gamestate.content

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
                EntityDefinition.ComponentDefinition.Settlement(),
                EntityDefinition.ComponentDefinition.Control(1f),
            ),
            construction = entityConstruction(work = 3) {
                allOf {
                    thisTile { biome(Tile.Biome.GRASSLAND) }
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
            components = listOf(
                EntityDefinition.ComponentDefinition.Settlement(defaultName = "Castle"),
                EntityDefinition.ComponentDefinition.Control(1.5f),
            ),
            construction = entityConstruction(work = 4) {
                allOf {
                    thisTile { biome(Tile.Biome.GRASSLAND) }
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
            components = listOf(
                EntityDefinition.ComponentDefinition.TileImprovement(),
                EntityDefinition.ComponentDefinition.Production(mapOf(Tile.Resource.METAL to 1f)),
            ),
            construction = entityConstruction(work = 2) {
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
            components = listOf(
                EntityDefinition.ComponentDefinition.TileImprovement(),
                EntityDefinition.ComponentDefinition.Production(mapOf(Tile.Resource.STONE to 1f)),
            ),
            construction = entityConstruction(work = 2) {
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
            components = listOf(
                EntityDefinition.ComponentDefinition.TileImprovement(),
                EntityDefinition.ComponentDefinition.Production(mapOf(Tile.Resource.WOOD to 1f)),
            ),
            construction = entityConstruction(work = 2) {
                allOf {
                    thisTile { biome(Tile.Biome.GRASSLAND) }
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
