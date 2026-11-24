package io.github.smiley4.strategygame.engine.tests

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.MapProjectDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.mapProjectDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.types.shouldBeInstanceOf

class MapProjectDefinitionDslTests : FreeSpec({

    "the project DSL" - {
        "builds nested conditions without constructor noise" {
            val definition = mapProjectDefinition(MapProjectDefinition.Key("mine")) {
                allOf {
                    thisTile { biome(Tile.Biome.GRASSLAND) }
                    not {
                        nearbyEntity(minDistance = 0, maxDistance = 1) { any() }
                    }
                }
            }

            val allOf = definition.condition.shouldBeInstanceOf<MapProjectDefinition.Condition.AllOf<*>>()
            allOf.conditions shouldHaveSize 2
        }
    }
})
