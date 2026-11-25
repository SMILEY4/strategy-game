package io.github.smiley4.strategygame.engine.simulation.turn.commands

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.MapProjectDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.MapProjectDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.PlayerCommand

internal class StartMapProjectCommandHandler(
    private val mapProjectDefinitionRegistry: MapProjectDefinitionRegistry
) : CommandHandler<PlayerCommand.StartMapProject> {

    override val commandType = PlayerCommand.StartMapProject::class

    override fun handle(gameState: GameStateContext, command: PlayerCommand.StartMapProject) {

        val tile = gameState.tiles.find { it.position == command.position }
            ?: throw IllegalArgumentException("Could not find tile for command (${command.position})")

        val definition = mapProjectDefinitionRegistry.getOrNull(command.definition)
            ?: throw IllegalArgumentException("Could not find definition for command (${command.definition})")


        // todo:
        //  get definition
        //  match condition
        //  create entity for project (with duration until completion)

//        val realm = gameState.realms.first { it.user == command.playerId }
//        val targetTile = gameState.tiles.first { it.position == command.location }
//
//        // validate
//        val validationResult = settlementValidation.validate(gameState, command.location, realm.id)
//        if (validationResult != null) {
//            throw IllegalArgumentException("Invalid settlement command : $validationResult")
//        }
//
//        // create settlement
//        val settlement = Entity(
//            id = Entity.Id(),
//            owner = realm.id,
//            components = listOf(
//                EntityComponent.Position(tile = targetTile.ref()),
//                EntityComponent.Settlement(name = command.name.trim(), isRealmCapital = true),
//                EntityComponent.Control(amount = 6f)
//            )
//        )
//        gameState.entities.add(settlement)
//
//        // set realm phase
//        realm.phase = RealmPhase.ESTABLISHED
//
//        // mark tile immediately as owned
//        targetTile.political.ownerRealm = realm.id

    }
}
