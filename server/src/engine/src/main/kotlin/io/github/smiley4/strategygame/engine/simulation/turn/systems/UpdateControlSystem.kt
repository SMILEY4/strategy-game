package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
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

    private fun update(gameState: GameStateContext, entity: Entity, control: EntityComponent.Control) {

        val walker = FloodTileWalker(entity.position.position, control.amount) { from, to ->
            1f
        }

        walker.walkTiles(gameState.tiles) { cursor ->
        }

    }

}
