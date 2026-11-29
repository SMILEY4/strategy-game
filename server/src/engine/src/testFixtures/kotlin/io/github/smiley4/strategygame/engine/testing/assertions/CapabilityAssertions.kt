package io.github.smiley4.strategygame.engine.testing.assertions

import io.github.smiley4.strategygame.engine.simulation.turn.tools.CapabilityEvaluator
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityKey
import io.github.smiley4.strategygame.engine.testing.Scenario
import io.kotest.matchers.shouldBe

fun Scenario.shouldHaveCapability(entityName: String, key: CapabilityKey, tier: Int) {
    val entity = entity(entityName)
    koin.get<CapabilityEvaluator>().evaluate(state, entity)[key] ?: 0 shouldBe tier
}
