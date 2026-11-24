package io.github.smiley4.strategygame.engine.simulation

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.shared.values.GameId

/**
 * Repository for persisting and retrieving the simulation state of a game.
 */
interface GameStateRepository {
    fun load(gameId: GameId): GameStateContext?
    fun save(gameId: GameId, game: GameStateContext)
    fun delete(gameId: GameId)
}
