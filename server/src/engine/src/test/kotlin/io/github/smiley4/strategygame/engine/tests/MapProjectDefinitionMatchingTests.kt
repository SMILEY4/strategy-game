package io.github.smiley4.strategygame.engine.tests

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entityConstruction
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.Color
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.shared.values.GameId
import io.github.smiley4.strategygame.shared.values.UserId
import io.kotest.core.spec.style.FreeSpec
import io.kotest.matchers.shouldBe

class EntityDefinitionMatchingTests : FreeSpec({

    "project condition matching" - {
        "evaluates the complete condition tree against game state" {
            val player = UserId()
            val realm = Realm(
                id = Realm.Id(),
                user = player,
                color = Color(0u.toUByte(), 0u.toUByte(), 0u.toUByte()),
                spawnLocation = HexPosition(0, 0),
            )
            val settlementKey = EntityDefinitionRegistry.KEY_SETTLEMENT
            val game = GameStateContext(
                id = GameId(),
                turn = 0,
                realms = mutableListOf(realm),
                tiles = mutableListOf(
                    tile(HexPosition(0, 0), realm.id, controlledBy = realm.id),
                    tile(HexPosition(1, 0), null, resource = Tile.Resource.METAL),
                ),
                entities = mutableListOf(
                    Entity(
                        id = Entity.Id(1),
                        owner = realm.id,
                        position = Tile.Ref(Tile.Id(101), HexPosition(1, 0)),
                        definition = settlementKey,
                        components = listOf(
                            EntityComponent.Control(1f),
                        ),
                    )
                ),
                routes = mutableListOf(),
            )
            val definition = entityConstruction(work = 1) {
                allOf {
                    thisTile { biome(Tile.Biome.GRASSLAND) }
                    nearbyTile(minDistance = 1, maxDistance = 1) {
                        hasResource(Tile.Resource.METAL)
                    }
                    nearbyEntity(minDistance = 1, maxDistance = 1) {
                        fromDefinition(settlementKey)
                    }
                    thisTile { controlledByCurrentPlayer(minimumAmount = 1f) }
                    not { nearbyEntity(minDistance = 0, maxDistance = 0) { any() } }
                }
            }

            definition.matches(game, HexPosition(0, 0), player) shouldBe true
            definition.matches(game, HexPosition(1, 0), player) shouldBe false
        }
    }
})

private fun tile(
    position: HexPosition,
    owner: Realm.Id?,
    resource: Tile.Resource? = null,
    controlledBy: Realm.Id? = null,
): Tile {
    val controlEntity = Entity.Id(position.q * 100 + position.r + 1)
    return Tile(
        id = Tile.Id(position.q * 100 + position.r + 1),
        position = position,
        world = Tile.WorldData(
            elevation = Tile.Elevation.FLAT,
            biome = Tile.Biome.GRASSLAND,
            feature = null,
            resources = resource?.let {
                listOf(Tile.ResourceDeposit(it, 10f, 10f, 0f, false))
            } ?: emptyList(),
        ),
        political = Tile.PoliticalData(
            discoveredBy = mutableSetOf(),
            control = controlledBy?.let {
                mutableMapOf(controlEntity to Tile.ControlEntry(controlEntity, it, null, 2f))
            } ?: mutableMapOf(),
            ownerRealm = owner,
            conversion = null,
        ),
        meta = Tile.Metadata(0, HexPosition(0, 0)),
    )
}
