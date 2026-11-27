package io.github.smiley4.strategygame.engine.simulation.gamestate.content

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile

class MapProjectDefinitionRegistry {

    companion object {
        val KEY_SETTLEMENT = MapProjectDefinition.Key("settlement")
        val KEY_CASTLE = MapProjectDefinition.Key("castle")
        val KEY_MINE = MapProjectDefinition.Key("mine")
        val KEY_QUARRY = MapProjectDefinition.Key("quarry")
        val KEY_FARMSTEAD = MapProjectDefinition.Key("farmstead")
    }

    private val definitions = listOf(
        mapProjectDefinition(KEY_SETTLEMENT, EntityDefinitionRegistry.KEY_SETTLEMENT) {
            allOf {
                // Check terrain.
                thisTile { biome(Tile.Biome.GRASSLAND) }
                anyOf {
                    thisTile { elevation(Tile.Elevation.FLAT) }
                    thisTile { elevation(Tile.Elevation.HILLS) }
                }
                // Check that the location is unoccupied and has enough space.
                not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                not {
                    nearbyEntity(minDistance = 0, maxDistance = 2) {
                        fromDefinition(KEY_SETTLEMENT)
                    }
                }
                // Check tile ownership and control.
                anyOf {
                    allOf {
                        thisTile { neutral() }
                        thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                    }
                    thisTile { ownedByCurrentPlayer() }
                }
            }
        },
        mapProjectDefinition(KEY_MINE, EntityDefinitionRegistry.KEY_MINE) {
            allOf {
                // Check terrain.
                thisTile { hasResource(Tile.Resource.METAL) }
                // Check that the location is unoccupied
                not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                // Check tile ownership and control.
                anyOf {
                    allOf {
                        thisTile { neutral() }
                        thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                    }
                    thisTile { ownedByCurrentPlayer() }
                }
            }
        },
        mapProjectDefinition(KEY_QUARRY, EntityDefinitionRegistry.KEY_QUARRY) {
            allOf {
                // Check terrain.
                thisTile { hasResource(Tile.Resource.STONE) }
                // Check that the location is unoccupied
                not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                // Check tile ownership and control.
                anyOf {
                    allOf {
                        thisTile { neutral() }
                        thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                    }
                    thisTile { ownedByCurrentPlayer() }
                }
            }
        },
        mapProjectDefinition(KEY_FARMSTEAD, EntityDefinitionRegistry.KEY_FARMSTEAD) {
            allOf {
                // Check terrain.
                thisTile { biome(Tile.Biome.GRASSLAND) }
                anyOf {
                    thisTile { elevation(Tile.Elevation.FLAT) }
                    thisTile { elevation(Tile.Elevation.HILLS) }
                }
                // Check that the location is unoccupied
                not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                // Check tile ownership and control.
                anyOf {
                    allOf {
                        thisTile { neutral() }
                        thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                    }
                    thisTile { ownedByCurrentPlayer() }
                }
            }
        },
        mapProjectDefinition(KEY_CASTLE, EntityDefinitionRegistry.KEY_CASTLE) {
            allOf {
                // Check terrain.
                thisTile { biome(Tile.Biome.GRASSLAND) }
                // Check that the location is unoccupied
                not { nearbyEntity(minDistance = 0, maxDistance = 1) { any() } }
                // Check tile ownership and control.
                anyOf {
                    allOf {
                        thisTile { neutral() }
                        thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                    }
                    thisTile { ownedByCurrentPlayer() }
                }
            }
        }
    )

    fun get(key: MapProjectDefinition.Key): MapProjectDefinition {
        return definitions.first { it.key == key }
    }

    fun getOrNull(key: MapProjectDefinition.Key): MapProjectDefinition? {
        return definitions.find { it.key == key }
    }

}
