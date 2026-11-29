package io.github.smiley4.strategygame.engine.testing.builder

import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.Color
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.RealmPhase
import io.github.smiley4.strategygame.shared.values.UserId

class RealmBuilder internal constructor(
    private val name: String,
    private val player: String,
    private val color: Color,
    private val phase: RealmPhase,
    private val spawnLocation: HexPosition,
) {
    internal fun build(players: Map<String, UserId>, id: Int): Realm = Realm(
        id = Realm.Id(id),
        user = players[player] ?: error("Unknown player '$player' for realm '$name'"),
        color = color,
        phase = phase,
        spawnLocation = spawnLocation,
    )
}