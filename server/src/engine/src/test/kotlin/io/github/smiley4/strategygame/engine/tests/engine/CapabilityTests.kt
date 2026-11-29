package io.github.smiley4.strategygame.engine.tests.engine

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.PlayerCommand
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.testing.assertions.shouldHaveCapability
import io.github.smiley4.strategygame.engine.testing.assertions.shouldHaveEntityAt
import io.github.smiley4.strategygame.engine.testing.scenario
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.collections.shouldHaveSize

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
                scenario.shouldHaveCapability("settlement", CapabilityRegistry.AGRICULTURE, 2)
            }
        }

        "should not derive agriculture from unsuitable terrain" {
            scenario {
                player("player")
                realm("home", player = "player")
                tile("ocean") {
                    owner = "home"
                    biome = io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile.Biome.OCEAN
                }
                entity("settlement") {
                    definition = EntityDefinitionRegistry.KEY_SETTLEMENT
                    owner = "home"
                    position = "ocean"
                }
            }.use { scenario ->
                scenario.shouldHaveCapability("settlement", CapabilityRegistry.AGRICULTURE, 0)
            }
        }

        "should reduce a shared capability by one tier per route" {
            scenario {
                player("player")
                realm("home", player = "player")
                tile("source") { owner = "home" }
                tile("target") { owner = "home"; position = HexPosition(1, 0) }
                entity("source") {
                    definition = EntityDefinitionRegistry.KEY_SETTLEMENT
                    owner = "home"
                    position = "source"
                }
                entity("target") {
                    owner = "home"
                    position = "target"
                }
                route {
                    from = "source"
                    to = "target"
                }
            }.use { scenario ->
                scenario.shouldHaveCapability("source", CapabilityRegistry.AGRICULTURE, 2)
                scenario.shouldHaveCapability("target", CapabilityRegistry.AGRICULTURE, 1)
            }
        }
    }

    "capability construction requirements" - {

        "should allow a farmstead when the player has agriculture" {
            scenario {
                player("player")
                realm("home", player = "player")
                tile("settlement-site") { owner = "home" }
                tile("farm-site") { owner = "home"; position = HexPosition(2, 0) }
                entity("settlement") {
                    definition = EntityDefinitionRegistry.KEY_SETTLEMENT
                    owner = "home"
                    position = "settlement-site"
                }
            }.use { scenario ->
                scenario.runTurn(
                    listOf(
                        PlayerCommand.StartMapProject(
                            playerId = scenario.player("player"),
                            position = scenario.tile("farm-site").position,
                            entityToConstruct = EntityDefinitionRegistry.KEY_FARMSTEAD,
                        ),
                    ),
                )

                scenario.state.entities shouldHaveSize 2
                scenario.shouldHaveEntityAt(
                    "farm-site",
                    EntityDefinitionRegistry.KEY_CONSTRUCTION_PROJECT,
                )
            }
        }

        "should reject a farmstead when the player has no agriculture" {
            scenario {
                player("player")
                realm("home", player = "player")
                tile("farm-site") { owner = "home" }
            }.use { scenario ->
                shouldThrow<IllegalArgumentException> {
                    scenario.runTurn(
                        listOf(
                            PlayerCommand.StartMapProject(
                                playerId = scenario.player("player"),
                                position = scenario.tile("farm-site").position,
                                entityToConstruct = EntityDefinitionRegistry.KEY_FARMSTEAD,
                            ),
                        ),
                    )
                }
            }
        }
    }
})
