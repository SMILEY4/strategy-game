package io.github.smiley4.strategygame.engine.simulation.gamestate.runtime

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.shared.values.UserId

sealed interface PlayerCommand {

    val playerId: UserId

    class StartMapProject(
        override val playerId: UserId,
        val position: HexPosition,
        val entityToConstruct: EntityDefinition.Key,
    ) : PlayerCommand

}
