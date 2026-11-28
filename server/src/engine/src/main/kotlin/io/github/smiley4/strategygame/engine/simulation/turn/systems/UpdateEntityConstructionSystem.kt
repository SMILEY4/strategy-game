package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.turn.tools.EntityConstructionFactory
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext

internal class UpdateEntityConstructionSystem(
    private val entityConstructionFactory: EntityConstructionFactory,
) : GameSystem {

    override fun execute(gameState: GameStateContext) {
        gameState.entities
            .filter { it.hasComponent<EntityComponent.ConstructionProject>() }
            .mapNotNull { entity ->
                val constructionProject = entity.getComponent<EntityComponent.ConstructionProject>()
                constructionProject.workRemaining -= 1
                entity.takeIf { constructionProject.workRemaining <= 0 }
            }
            .forEach { projectEntity ->
                complete(projectEntity, gameState)
            }
    }

    private fun complete(constructionProjectEntity: Entity, gameState: GameStateContext) {
        val replacement = entityConstructionFactory.create(constructionProjectEntity)
        gameState.entities.remove(constructionProjectEntity)
        gameState.entities.add(replacement)
    }
}
