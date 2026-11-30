package io.github.smiley4.strategygame.engine.simulation.turn

import io.github.smiley4.strategygame.engine.simulation.GameSettings
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.PlayerCommand
import io.github.smiley4.strategygame.engine.simulation.turn.commands.CommandHandler
import io.github.smiley4.strategygame.engine.simulation.turn.commands.StartMapProjectCommandHandler
import io.github.smiley4.strategygame.engine.simulation.turn.systems.GameSystem
import io.github.smiley4.strategygame.engine.simulation.turn.systems.UpdateCapabilitiesSystem
import io.github.smiley4.strategygame.engine.simulation.turn.systems.UpdateControlSystem
import io.github.smiley4.strategygame.engine.simulation.turn.systems.UpdateEntityConstructionSystem
import io.github.smiley4.strategygame.engine.simulation.turn.systems.UpdateTerritorySystem
import io.github.smiley4.strategygame.engine.simulation.turn.tools.EntityConstructionFactory

/*

PIPELINE
========

basis
- game state + commands as input
- everything can emit events -> stored in context, discarded at start of next turn, no "event handlers"

1. Commands & Command Handlers
	- commands are sorted
	- for each command: call correct handler
	- handlers execute command

2. Systems
	- run every turn in same order
	- order of systems
	- each system independent

3. Triggers
	- all triggers checked every turn
	- check condition (gamestate + events)
	- if condition met -> trigger effect
	- maybe: different type of triggers?
		- when condition if met  (e.g. x > 10 -> triggers every turn if true )
		- when condition changes from true to false (e.g. x > 10 -> only triggers 1x when it changes to true)
		- with cooldown
		- ...
 */

internal class TurnService(
    settings: GameSettings,
    entityDefinitions: EntityDefinitionRegistry,
    capabilityDefinitions: CapabilityDefinitionRegistry,
    entityConstructionFactory: EntityConstructionFactory,
) {

    private val commandHandlers = listOf(
        StartMapProjectCommandHandler(entityDefinitions),
    )

    private val systems = listOf<GameSystem>(
        UpdateEntityConstructionSystem(entityConstructionFactory),
        UpdateControlSystem(),
        UpdateTerritorySystem(settings),
        UpdateCapabilitiesSystem(entityDefinitions, capabilityDefinitions)
    )

    fun execute(gameState: GameStateContext, commands: Collection<PlayerCommand>) {

        // 1. execute all commands
        commands
            .sortedBy { it::class.simpleName }
            .associateWith { command ->
                commandHandlers.find { it.commandType == command::class }
                    ?: throw IllegalArgumentException("No command handler for '${command::class.simpleName}'")
            }
            .forEach { (command, handler) ->
                @Suppress("UNCHECKED_CAST")
                (handler as CommandHandler<PlayerCommand>).handle(gameState, command)
            }

        // 2. run common game systems
        systems.forEach { system ->
            system.execute(gameState)
        }

        // 3. handle triggers

        // 4. finalize turn
        gameState.turn++

    }

}
