package io.github.smiley4.strategygame.engine.simulation.gamestate.runtime

import io.github.smiley4.strategygame.shared.values.GameId

/**
 * Mutable container for the full simulation state of a game at a given turn.
 */
class GameStateContext(
    val id: GameId,
    var turn: Int,
    val realms: MutableList<Realm>,
    val tiles: MutableList<Tile>,
    val entities: MutableList<Entity>,
    val routes: MutableList<Route>
)
