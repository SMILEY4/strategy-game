package io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.economicgoods.EconomicGoodDefinition

sealed interface EntityComponentDefinition {

    data class Control(
        val amount: Float
    ) : EntityComponentDefinition

    data class EconomicGoodsProvider(
        val good: EconomicGoodDefinition.Key
    ) : EntityComponentDefinition

}
