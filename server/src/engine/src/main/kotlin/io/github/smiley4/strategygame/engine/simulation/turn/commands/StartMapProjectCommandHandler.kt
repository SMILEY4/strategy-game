package io.github.smiley4.strategygame.engine.simulation.turn.commands

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.MapProjectDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.MapProjectDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.PlayerCommand

internal class StartMapProjectCommandHandler(
    private val mapProjectDefinitionRegistry: MapProjectDefinitionRegistry,
    private val entityDefinitionRegistry: EntityDefinitionRegistry
) : CommandHandler<PlayerCommand.StartMapProject> {

    override val commandType = PlayerCommand.StartMapProject::class

    override fun handle(gameState: GameStateContext, command: PlayerCommand.StartMapProject) {

        val tile = gameState.tiles.find { it.position == command.position }
            ?: throw IllegalArgumentException("Could not find tile for command (${command.position})")

        val realm = gameState.realms.find { it.user == command.playerId }
            ?: throw IllegalArgumentException("Could not find realm for command (${command.playerId})")

        val mapProjectDefinition = mapProjectDefinitionRegistry.getOrNull(command.definition)
            ?: throw IllegalArgumentException("Could not find definition for command (${command.definition})")

        val valid = mapProjectDefinition.condition.matches(
            MapProjectDefinition.MatchContext(
                game = gameState,
                location = command.position,
                player = command.playerId,
                entityDefinitions = emptyMap(),
            )
        )
        if (!valid) {
            throw IllegalArgumentException("Project with command not valid")
        }

        val entityDefinition = entityDefinitionRegistry.get(EntityDefinitionRegistry.KEY_MAP_PROJECT) as EntityDefinition.MapProject

        val entity = Entity(
            id = Entity.Id(),
            definition = entityDefinition.key,
            owner = realm.id,
            position = tile.position,
            components = listOf(
                EntityComponent.ConstructionProgress(
                    turnsRemaining = entityDefinition.duration,
                    result = mapProjectDefinition.result
                )
            ),
        )

        gameState.entities.add(entity)

    }
}
