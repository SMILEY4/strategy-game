package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.simulation.turn.tools.FloodTileWalker

internal class UpdateControlSystem : GameSystem {

    override fun execute(gameState: GameStateContext) {

        gameState.tiles.forEach {
            it.political.control.clear()
        }

        gameState.entities
            .asSequence()
            .filter { it.hasComponent<EntityComponent.Control>() }
            .map { it to it.getComponent<EntityComponent.Control>() }
            .forEach { (entity, control) -> update(gameState, entity, control) }

    }

    private fun update(gameState: GameStateContext, entity: Entity, controlComponent: EntityComponent.Control) {

        val walker = FloodTileWalker(entity.position.position, controlComponent.amount) { from, to ->
            if (!from.political.discoveredBy.contains(entity.owner)) {
                Float.POSITIVE_INFINITY
            }
            when {
                (to.world.terrain == Tile.Terrain.OCEAN) -> Float.POSITIVE_INFINITY
                (to.world.elevation == Tile.Elevation.MOUNTAINS) -> 5f
                (to.world.elevation == Tile.Elevation.HILLS) -> 2f
                (to.world.terrain == Tile.Terrain.FOREST) -> 1.5f
                else -> 1.0f
            }
        }

        walker.walkTiles(gameState.tiles) { cursor ->
            val (tile, controlAmount) = cursor.current
            tile.political.control[entity.id] = Tile.ControlEntry(
                realm = entity.owner,
                entity = entity.id,
                amount = controlAmount,
            )
            tile.political.discoveredBy.add(entity.owner)
        }

    }

}
