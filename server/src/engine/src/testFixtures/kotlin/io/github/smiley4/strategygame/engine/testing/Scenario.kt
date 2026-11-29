package io.github.smiley4.strategygame.engine.testing

import io.github.smiley4.strategygame.engine.game.GameService
import io.github.smiley4.strategygame.engine.simulation.GameStateRepository
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.PlayerCommand
import io.github.smiley4.strategygame.engine.simulation.turn.TurnService
import io.github.smiley4.strategygame.engine.testing.builder.ScenarioBuilder
import io.github.smiley4.strategygame.shared.values.GameId
import io.github.smiley4.strategygame.shared.values.MatchId
import io.github.smiley4.strategygame.shared.values.UserId
import kotlinx.coroutines.runBlocking
import org.koin.core.Koin

fun scenario(block: ScenarioBuilder.() -> Unit): Scenario =
    ScenarioBuilder().apply(block).build()

class Scenario internal constructor(
    val application: SimulationTestApplication,
    var state: GameStateContext,
    val players: Map<String, UserId>,
    val realms: Map<String, io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm>,
    val tiles: Map<String, io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile>,
    val entities: Map<String, io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity>,
) : AutoCloseable {

    val koin: Koin get() = application.koin
    val gameStateRepository: GameStateRepository get() = koin.get()
    internal val turnService: TurnService get() = koin.get()
    val gameService: GameService get() = koin.get()
    val notifications: RecordingGameNotificationService get() = koin.get()

    init {
        gameStateRepository.save(state.id, state)
    }

    fun player(name: String): UserId = players[name] ?: error("Unknown scenario player '$name'")

    fun realm(name: String) = realms[name] ?: error("Unknown scenario realm '$name'")

    fun tile(name: String) = tiles[name] ?: error("Unknown scenario tile '$name'")

    fun entity(name: String) = entities[name] ?: error("Unknown scenario entity '$name'")

    fun runTurn(commands: Collection<PlayerCommand> = emptyList()) {
        turnService.execute(state, commands)
        gameStateRepository.save(state.id, state)
    }

    fun runTurns(count: Int, commands: (Int) -> Collection<PlayerCommand> = { emptyList() }) {
        require(count >= 0) { "Turn count must not be negative" }
        repeat(count) { index -> runTurn(commands(index)) }
    }

    fun createGame(): GameId = runBlocking {
        val gameId = gameService.create(MatchId(), players.values)
        val installedState = GameStateContext(
            id = gameId,
            turn = state.turn,
            realms = state.realms,
            tiles = state.tiles,
            entities = state.entities,
            routes = state.routes,
        )
        state = installedState
        gameStateRepository.save(gameId, installedState)
        gameId
    }

    fun submitTurn(playerName: String, commands: Collection<PlayerCommand>) = runBlocking {
        val gameId = state.id
        gameService.submitTurn(player(playerName), gameId, commands.toList())
        state = gameStateRepository.load(gameId) ?: error("Game '$gameId' was not persisted")
    }

    override fun close() {
        application.close()
    }
}
