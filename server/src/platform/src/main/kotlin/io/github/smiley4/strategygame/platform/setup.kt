package io.github.smiley4.strategygame.platform

import io.github.smiley4.ktoropenapi.route
import io.github.smiley4.strategygame.platform.match.eventhandler.GameCreatedEventHandler
import io.github.smiley4.strategygame.platform.match.MatchService
import io.github.smiley4.strategygame.platform.match.domain.MatchRepository
import io.github.smiley4.strategygame.platform.match.domain.MatchServiceImpl
import io.github.smiley4.strategygame.platform.match.infrastructure.InMemoryMatchRepository
import io.github.smiley4.strategygame.platform.routing.routeCreateMatch
import io.github.smiley4.strategygame.platform.routing.routeDeleteMatch
import io.github.smiley4.strategygame.platform.routing.routeFetchMatch
import io.github.smiley4.strategygame.platform.routing.routeGenerateMatch
import io.github.smiley4.strategygame.platform.routing.routeJoinMatch
import io.github.smiley4.strategygame.platform.routing.routeListMatches
import io.github.smiley4.strategygame.shared.infrastructure.RoutingAuthConstants
import io.ktor.server.auth.authenticate
import io.ktor.server.routing.Route
import org.koin.core.module.Module
import org.koin.core.module.dsl.createdAtStart
import org.koin.core.module.dsl.withOptions

/**
 * Register platform module dependencies in the Koin container.
 */
fun Module.dependenciesPlatform() {
    single { GameCreatedEventHandler(get(), get()) }.withOptions { createdAtStart() }

    single<MatchRepository> { InMemoryMatchRepository() }
    single<MatchService> { MatchServiceImpl(get(), get()) }
}

/**
 * Configure platform-related routes under the /api/platform prefix.
 */
fun Route.routingPlatform() {
    route("platform", {
        description = "Match handling"
        tags("platform")
    }) {
        authenticate(RoutingAuthConstants.AUTHKEY_USER_SESSION) {
            route("/match") { routeListMatches() }
            route("/match") { routeCreateMatch() }
            route("/match/{matchId}") { routeFetchMatch() }
            route("/match/{matchId}") { routeDeleteMatch() }
            route("/match/{matchId}") { routeJoinMatch() }
            route("/match/{matchId}/game") { routeGenerateMatch() }
        }
    }
}
