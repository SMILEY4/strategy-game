package io.github.smiley4.strategygame.engine.tests.engine

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.testing.assertions.shouldHaveCapability
import io.github.smiley4.strategygame.engine.testing.scenario
import io.kotest.core.spec.style.FreeSpec

class CapabilityTests : FreeSpec({

    "entity capabilities" - {

        "should derive agriculture from a settlement on grassland" {
            scenario {
                player("player")
                realm("home", player = "player")
                tile("grassland") {
                    owner = "home"
                }
                entity("settlement") {
                    definition = EntityDefinitionRegistry.KEY_SETTLEMENT
                    owner = "home"
                    position = "grassland"
                }
            }.use { scenario ->
                scenario.shouldHaveCapability("settlement", CapabilityDefinitionRegistry.AGRICULTURE, 2)
            }
        }

        "should not derive agriculture from unsuitable terrain" {
            scenario {
                player("player")
                realm("home", player = "player")
                tile("ocean") {
                    owner = "home"
                    terrain = io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile.Terrain.OCEAN
                }
                entity("settlement") {
                    definition = EntityDefinitionRegistry.KEY_SETTLEMENT
                    owner = "home"
                    position = "ocean"
                }
            }.use { scenario ->
                scenario.shouldHaveCapability("settlement", CapabilityDefinitionRegistry.AGRICULTURE, 0)
            }
        }

        "should reduce a shared capability by one tier per route" {
            scenario {
                player("player")
                realm("home", player = "player")
                tile("source") { owner = "home" }
                tile("target") {
                    owner = "home"
                    terrain = Tile.Terrain.OCEAN
                    position = HexPosition(1, 0)
                }
                entity("source") {
                    definition = EntityDefinitionRegistry.KEY_SETTLEMENT
                    owner = "home"
                    position = "source"
                }
                entity("target") {
                    definition = EntityDefinitionRegistry.KEY_FARMSTEAD
                    owner = "home"
                    position = "target"
                }
                route {
                    from = "source"
                    to = "target"
                }
            }.use { scenario ->
                scenario.shouldHaveCapability("source", CapabilityDefinitionRegistry.AGRICULTURE, 2)
                scenario.shouldHaveCapability("target", CapabilityDefinitionRegistry.AGRICULTURE, 1)
            }
        }
    }

    "entity capability relevance" - {

        "should evaluate a farmstead's relevant capability independently" {
            scenario {
                player("player")
                realm("home", player = "player")
                tile("farm-site") { owner = "home" }
                entity("farmstead") {
                    definition = EntityDefinitionRegistry.KEY_FARMSTEAD
                    owner = "home"
                    position = "farm-site"
                }
            }.use { scenario ->
                scenario.shouldHaveCapability("farmstead", CapabilityDefinitionRegistry.AGRICULTURE, 1)
            }
        }
    }
})
