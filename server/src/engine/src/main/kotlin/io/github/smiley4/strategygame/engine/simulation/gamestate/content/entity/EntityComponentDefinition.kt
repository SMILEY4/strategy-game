package io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinition

sealed interface EntityComponentDefinition {

    data class Control(val amount: Float) : EntityComponentDefinition

    data class Capabilities(val capabilities: Set<CapabilityDefinition.Key>) : EntityComponentDefinition

}
