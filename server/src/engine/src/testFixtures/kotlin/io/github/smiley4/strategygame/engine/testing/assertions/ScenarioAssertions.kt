package io.github.smiley4.strategygame.engine.testing.assertions

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.RealmPhase
import io.github.smiley4.strategygame.engine.testing.Scenario
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

fun Scenario.shouldBeAtTurn(expected: Int) {
    state.turn shouldBe expected
}

fun Scenario.shouldHaveEntityAt(tileName: String, definition: EntityDefinition.Key): Entity {
    val tile = tile(tileName)
    return state.entities.firstOrNull { it.position.id == tile.id && it.definition == definition }
        ?: error("Expected entity '$definition' at tile '$tileName', but found ${state.entities}")
}

fun Scenario.shouldHaveEntity(name: String, definition: EntityDefinition.Key): Entity {
    val entity = entity(name)
    entity.definition shouldBe definition
    return entity
}

fun Entity.shouldHaveComponent(component: EntityComponent) {
    components shouldContain component
}

fun Scenario.shouldBeOwnedBy(tileName: String, realmName: String) {
    tile(tileName).political.ownerRealm shouldBe realm(realmName).id
}

fun Scenario.shouldHaveRealm(name: String, phase: RealmPhase) {
    realm(name).phase shouldBe phase
}
