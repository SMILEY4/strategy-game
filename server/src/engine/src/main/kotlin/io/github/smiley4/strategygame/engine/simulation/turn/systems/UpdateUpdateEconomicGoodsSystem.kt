package io.github.smiley4.strategygame.engine.simulation.turn.systems

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.economicgoods.EconomicGoodDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext

class UpdateUpdateEconomicGoodsSystem : GameSystem {

    private class Ledger(
        val entities: MutableMap<Entity.Id, EntityLedger> = mutableMapOf()
    ) {
        operator fun get(key: Entity.Id): EntityLedger = entities.getOrPut(key) { EntityLedger() }
    }

    private class EntityLedger(
        val goods: MutableMap<EconomicGoodDefinition.Key, GoodsLedger> = mutableMapOf()
    ) {
        operator fun get(key: EconomicGoodDefinition.Key): GoodsLedger = goods.getOrPut(key) { GoodsLedger() }
    }

    private class GoodsLedger(
        var amountProvidedLocal: Float = 0.0f,
        var amountDemandLocal: Float = 0.0f,
    )

    override fun execute(gameState: GameStateContext) {

        val ledger = Ledger()

        gameState.entities
            .filter { it.hasComponent<EntityComponent.EconomicGoodsProvider>() }
            .map { it to it.getComponent<EntityComponent.EconomicGoodsProvider>() }
            .forEach { (entity, component) -> updateProvider(ledger, entity, component) }

    }

    private fun updateProvider(ledger: Ledger, entity: Entity, component: EntityComponent.EconomicGoodsProvider) {
        component.goods.forEach { (providedGood, providedAmount) ->
            ledger[entity.id][providedGood].amountProvidedLocal += providedAmount
        }
    }

}