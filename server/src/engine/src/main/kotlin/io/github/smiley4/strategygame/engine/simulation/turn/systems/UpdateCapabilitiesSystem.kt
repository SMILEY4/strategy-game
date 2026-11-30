package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityComponentDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext

internal class UpdateCapabilitiesSystem(
    private val entityDefinitionRegistry: EntityDefinitionRegistry,
    private val capabilityDefinitionRegistry: CapabilityDefinitionRegistry,
) : GameSystem {

    override fun execute(gameState: GameStateContext) {
        gameState.entities
            .filter { it.hasComponent<EntityComponent.Capabilities>() }
            .map { it to it.getComponent<EntityComponent.Capabilities>() }
            .forEach { (entity, capabilities) -> update(gameState, entity, capabilities) }
    }

    private fun update(gameState: GameStateContext, entity: Entity, capabilitiesComponent: EntityComponent.Capabilities) {

        val prevEntityCapabilities = capabilitiesComponent.capabilities.toMap()
        capabilitiesComponent.capabilities.clear()

        val entityCapabilitiesDefinition = entityDefinitionRegistry
            .get(entity.definition)
            .components
            .filterIsInstance<EntityComponentDefinition.Capabilities>()
            .first()

        entityCapabilitiesDefinition.capabilities.forEach { capabilityKey ->

            val capabilityDefinition = capabilityDefinitionRegistry.get(capabilityKey)

            val matchContext = CapabilityDefinition.MatchContext(
                game = gameState,
                entity = entity,
                entityCapabilities = prevEntityCapabilities
            )

            var capabilityLevel = 0
            for (tier in capabilityDefinition.tiers.sortedBy { it.level }) {
                val matches = tier.condition.matches(matchContext)
                if (matches) {
                    capabilityLevel = tier.level
                } else {
                    break
                }
            }

            capabilitiesComponent.capabilities[capabilityKey] = capabilityLevel

        }

    }

}