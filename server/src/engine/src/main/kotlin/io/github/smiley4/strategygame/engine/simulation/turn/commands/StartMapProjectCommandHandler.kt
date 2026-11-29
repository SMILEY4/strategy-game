package io.github.smiley4.strategygame.engine.simulation.turn.commands

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.turn.tools.CapabilityEvaluator
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.PlayerCommand

internal class StartMapProjectCommandHandler(
    private val entityDefinitionRegistry: EntityDefinitionRegistry,
    private val capabilityEvaluator: CapabilityEvaluator,
) : CommandHandler<PlayerCommand.StartMapProject> {

    override val commandType = PlayerCommand.StartMapProject::class

    override fun handle(gameState: GameStateContext, command: PlayerCommand.StartMapProject) {

        val tile = gameState.tiles.find { it.position == command.position }
            ?: throw IllegalArgumentException("Could not find tile for command (${command.position})")

        val realm = gameState.realms.find { it.user == command.playerId }
            ?: throw IllegalArgumentException("Could not find realm for command (${command.playerId})")

        val entityDefinitionToConstruct = entityDefinitionRegistry.getOrNull(command.entityToConstruct)
            ?: throw IllegalArgumentException("Could not find definition for command (${command.entityToConstruct})")

        val constructionDefinition = entityDefinitionToConstruct.construction
            ?: throw IllegalArgumentException("Entity '${command.entityToConstruct}' cannot be constructed")

        val valid = constructionDefinition.matches(
            game = gameState,
            location = command.position,
            player = command.playerId,
            capabilityEvaluator = capabilityEvaluator,
        )
        if (!valid) {
            throw IllegalArgumentException("Project with command not valid")
        }

        val constructionEntity = Entity(
            id = Entity.Id(),
            owner = realm.id,
            position = tile.ref(),
            definition = EntityDefinitionRegistry.KEY_CONSTRUCTION_PROJECT,
            components = listOf(
                EntityComponent.ConstructionProject(
                    result = entityDefinitionToConstruct.key,
                    workRemaining = constructionDefinition.requiredTurns,
                ),
            ),
        )

        gameState.entities.add(constructionEntity)

    }
}
