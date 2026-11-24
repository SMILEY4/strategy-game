package io.github.smiley4.strategygame.engine.game.domain

import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.PlayerCommand
import io.github.smiley4.strategygame.shared.values.GameId
import io.github.smiley4.strategygame.shared.values.UserId

data class GameSnapshot(
    val id: GameId,
    val players: Set<UserId>,
    // todo: use Command snapshot, one generic class with base command data (user, commandId, type, etc + generic payload as JsonElement)
    val pendingCommands: Map<UserId, List<PlayerCommand>>
)
