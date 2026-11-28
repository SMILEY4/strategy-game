package io.github.smiley4.strategygame.engine.testing

import com.lectra.koson.ObjectType
import io.github.smiley4.strategygame.engine.dependenciesEngine
import io.github.smiley4.strategygame.engine.game.domain.GameNotificationService
import io.github.smiley4.strategygame.shared.eventbus.Event
import io.github.smiley4.strategygame.shared.eventbus.ReadableEventBus
import io.github.smiley4.strategygame.shared.eventbus.WritableEventBus
import io.github.smiley4.strategygame.shared.values.GameId
import io.github.smiley4.strategygame.shared.values.UserId
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.koin.core.Koin
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module

class SimulationTestApplication : AutoCloseable {

    private val application: KoinApplication = koinApplication {
        modules(
            module { dependenciesEngine() },
            module {
                val eventBus = RecordingEventBus()
                single<WritableEventBus> { eventBus }
                single<ReadableEventBus> { eventBus }

                val notifications = RecordingGameNotificationService()
                single<GameNotificationService> { notifications }
                single<RecordingGameNotificationService> { notifications }
            },
        )
    }

    val koin: Koin get() = application.koin

    override fun close() {
        application.close()
    }
}

class RecordingEventBus : ReadableEventBus, WritableEventBus {

    private val mutableEvents = MutableSharedFlow<Event>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND,
    )

    val recordedEvents = mutableListOf<Event>()
    override val events = mutableEvents.asSharedFlow()

    override suspend fun emit(event: Event) {
        recordedEvents += event
        mutableEvents.emit(event)
    }
}

class RecordingGameNotificationService : GameNotificationService {

    private val connections = mutableSetOf<Pair<GameId, UserId>>()
    val sentGameStates = mutableListOf<Triple<GameId, UserId, ObjectType>>()

    fun connect(gameId: GameId, userId: UserId) {
        connections += gameId to userId
    }

    override suspend fun disconnect(gameId: GameId, userId: UserId) {
        connections -= gameId to userId
    }

    override suspend fun sendGameState(gameId: GameId, userId: UserId, gameState: ObjectType) {
        sentGameStates += Triple(gameId, userId, gameState)
    }

    override fun getConnectedGames(userId: UserId): List<GameId> =
        connections.filter { it.second == userId }.map { it.first }

    override fun getConnectedUsers(gameId: GameId): List<UserId> =
        connections.filter { it.first == gameId }.map { it.second }
}
