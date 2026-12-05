package io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity

sealed interface EntityComponentDefinition {

    data class Control(val amount: Float) : EntityComponentDefinition

}
