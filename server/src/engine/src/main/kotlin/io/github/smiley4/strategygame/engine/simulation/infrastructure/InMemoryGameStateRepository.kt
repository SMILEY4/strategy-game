package io.github.smiley4.strategygame.engine.simulation.infrastructure

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.GameStateRepository
import io.github.smiley4.strategygame.shared.values.GameId

/**
 * In-memory implementation of [GameStateRepository].
 */
class InMemoryGameStateRepository : GameStateRepository {

    val gameContexts = mutableMapOf<GameId, GameStateContext>()

    @Synchronized
    override fun load(gameId: GameId): GameStateContext? {
        return gameContexts[gameId]
    }

    @Synchronized
    override fun save(gameId: GameId, game: GameStateContext) {
        gameContexts[gameId] = game
    }

    @Synchronized
    override fun delete(gameId: GameId) {
        gameContexts.remove(gameId)
    }

}
