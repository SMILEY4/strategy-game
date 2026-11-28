package io.github.smiley4.strategygame.engine.tests

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.PlayerCommand
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.testing.scenario
import io.github.smiley4.strategygame.engine.testing.shouldBeAtTurn
import io.github.smiley4.strategygame.engine.testing.shouldBeOwnedBy
import io.github.smiley4.strategygame.engine.testing.shouldHaveEntityAt
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class SimulationScenarioTests : FreeSpec({

    "a scenario can execute the production turn pipeline" {
        scenario {
            player("alice")
            realm("red", player = "alice")
            tile("mine-site") {
                position = HexPosition(0, 0)
                owner = "red"
                resource(Tile.Resource.METAL, 10f)
            }
        }.use { game ->
            game.runTurn(
                listOf(
                    PlayerCommand.StartMapProject(
                        playerId = game.player("alice"),
                        position = game.tile("mine-site").position,
                        entityToConstruct = EntityDefinitionRegistry.KEY_MINE,
                    )
                )
            )

            game.shouldBeAtTurn(1)
            game.shouldBeOwnedBy("mine-site", "red")
            val project = game.shouldHaveEntityAt(
                "mine-site",
                EntityDefinitionRegistry.KEY_CONSTRUCTION_PROJECT,
            )
            project.getComponent<EntityComponent.ConstructionProject>().workRemaining shouldBe 1
        }
    }

    "a scenario can submit turns through the game service" {
        scenario {
            player("alice")
            realm("red", player = "alice")
            tile("mine-site") {
                position = HexPosition(0, 0)
                owner = "red"
                resource(Tile.Resource.METAL, 10f)
            }
        }.use { game ->
            game.createGame()
            game.submitTurn(
                "alice",
                listOf(game.startMapProject("alice", "mine-site", EntityDefinitionRegistry.KEY_MINE)),
            )

            game.shouldBeAtTurn(1)
            game.shouldHaveEntityAt("mine-site", EntityDefinitionRegistry.KEY_CONSTRUCTION_PROJECT)
        }
    }
})
