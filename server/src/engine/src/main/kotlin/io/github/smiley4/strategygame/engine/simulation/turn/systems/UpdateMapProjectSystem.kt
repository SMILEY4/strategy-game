package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext

internal class UpdateMapProjectSystem : GameSystem {

    override fun execute(gameState: GameStateContext) {
        gameState.entities.filter { it.definition == EntityDefinitionRegistry.KEY_MAP_PROJECT }.forEach { entity ->
            update(entity, gameState)
        }
    }

    private fun update(entity: Entity, gameState: GameStateContext) {

        val constructionComponent = entity.getComponent<EntityComponent.ConstructionProgress>()

        if (constructionComponent.turnsRemaining <= 0) {
            gameState.entities.remove(entity)
            gameState.entities.add(
                Entity(
                    id = Entity.Id(),
                    definition = constructionComponent.result,
                    owner = entity.owner,
                    position = entity.position,
                    components = listOf(
                        // TODO
                    ),
                )
            )

        } else {
            constructionComponent.turnsRemaining -= 1
        }


    }

}
