package io.github.smiley4.strategygame.identity.auth.infrastructure

import io.github.smiley4.strategygame.identity.auth.domain.Session
import io.github.smiley4.strategygame.identity.auth.domain.SessionRepository
import io.github.smiley4.strategygame.identity.auth.domain.SessionSnapshot
import io.github.smiley4.strategygame.identity.auth.domain.SessionToken

/**
 * Implementation of a [SessionRepository]
 */
internal class InMemorySessionRepository : SessionRepository {

    private val sessions = mutableListOf<SessionSnapshot>()

    @Synchronized
    override fun save(session: Session) {
        sessions.removeIf { it.token == session.getToken() }
        sessions.add(session.toSnapshot())
    }

    @Synchronized
    override fun delete(session: Session) {
        sessions.removeIf { it.token == session.getToken() }
    }

    @Synchronized
    override fun findByToken(token: SessionToken): Session? {
        return sessions
            .find { it.token == token }
            ?.let { Session(it) }
    }
}
