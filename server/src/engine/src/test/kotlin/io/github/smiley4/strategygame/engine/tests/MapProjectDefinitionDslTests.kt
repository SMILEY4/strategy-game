package io.github.smiley4.strategygame.engine.tests

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entityConstruction
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.types.shouldBeInstanceOf

class EntityDefinitionDslTests : FreeSpec({

    "the project DSL" - {
        "builds nested conditions without constructor noise" {
            val definition = entityConstruction(work = 1) {
                allOf {
                    thisTile { biome(Tile.Biome.GRASSLAND) }
                    not {
                        nearbyEntity(minDistance = 0, maxDistance = 1) { any() }
                    }
                }
            }

            val allOf = definition.condition.shouldBeInstanceOf<EntityDefinition.Condition.AllOf<*>>()
            allOf.conditions shouldHaveSize 2
        }
    }
})
