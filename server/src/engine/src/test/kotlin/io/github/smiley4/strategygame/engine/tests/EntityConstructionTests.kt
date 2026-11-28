package io.github.smiley4.strategygame.engine.tests

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.ConstructionModifier
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.effectiveWork
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityFactory
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.simulation.turn.systems.UpdateEntityConstructionSystem
import io.github.smiley4.strategygame.shared.values.GameId
import io.github.smiley4.strategygame.shared.values.UserId
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class EntityConstructionTests : FreeSpec({
    "construction work" - {
        "applies captured modifiers" {
            val definition = EntityDefinition.Construction(
                condition = EntityDefinition.Condition.AnyOf<EntityDefinition.Condition>(emptyList()),
                work = 10,
            )

            definition.effectiveWork(
                listOf(ConstructionModifier("has workshop", workMultiplier = 0.5f, workDelta = 2))
            ) shouldBe 6
        }

        "replaces a completed project with a defined entity" {
            val player = UserId()
            val realm = Realm(Realm.Id(), player, io.github.smiley4.strategygame.engine.simulation.gamestate.domain.Color(0u.toUByte(), 0u.toUByte(), 0u.toUByte()), HexPosition(0, 0))
            val tile = Tile(
                id = Tile.Id(1),
                position = HexPosition(0, 0),
                world = Tile.WorldData(Tile.Elevation.FLAT, Tile.Biome.GRASSLAND, null, emptyList()),
                political = Tile.PoliticalData(mutableSetOf(), mutableMapOf(), null, null),
                meta = Tile.Metadata(0, HexPosition(0, 0)),
            )
            val project = Entity(
                id = Entity.Id(42),
                owner = realm.id,
                position = tile.ref(),
                components = listOf(
                    EntityComponent.ConstructionProject(
                        result = EntityDefinitionRegistry.KEY_MINE,
                        workRemaining = 1,
                    ),
                ),
                definition = EntityDefinitionRegistry.KEY_CONSTRUCTION_PROJECT,
            )
            val game = GameStateContext(GameId(), 0, mutableListOf(realm), mutableListOf(tile), mutableListOf(project), mutableListOf())

            UpdateEntityConstructionSystem(EntityFactory(EntityDefinitionRegistry())).execute(game)

            game.entities.single().id shouldBe Entity.Id(42)
            game.entities.single().definition shouldBe EntityDefinitionRegistry.KEY_MINE
            game.entities.single().hasComponent<EntityComponent.TileImprovement>() shouldBe true
            game.entities.single().hasComponent<EntityComponent.ConstructionProject>() shouldBe false
        }
    }
})
