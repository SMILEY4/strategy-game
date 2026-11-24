package io.github.smiley4.strategygame.engine.simulation.gamestate.runtime

import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.Color
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.shared.values.UserId
import kotlin.random.Random

data class Realm(
    val id: Id,
    val user: UserId,
    val color: Color,
    var phase: RealmPhase = RealmPhase.FOUNDING,
    var spawnLocation: HexPosition,
) {

    @JvmInline
    value class Id(val id: Int = Random.nextInt(from = 1, until = Int.MAX_VALUE))

}

enum class RealmPhase {
    FOUNDING,
    ESTABLISHED,
}
