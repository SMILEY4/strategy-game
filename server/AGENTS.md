# Server Agent Instructions

These instructions supplement the repository-level `AGENTS.md`.

## Working Directory

Run server commands from `server/`, where the Gradle wrapper is located:

```sh
./gradlew build
./gradlew test
```

Do not assume the application server is running unless the task explicitly requires it.

## Verification

Use the narrowest relevant check first:

```sh
./gradlew classes
./gradlew detekt
./gradlew test
./gradlew check detekt
```

Tests use Kotest and JUnit Platform. The engine scenario testkit lives in
`src/engine/src/testFixtures` and uses the real engine Koin module. Prefer those
fixtures for simulation integration tests instead of constructing `TurnService`,
`SimulationService`, or their dependencies manually.

## Verification Contract

Use the narrowest check that answers the current question:

| Question | Command |
| --- | --- |
| Does production code compile? | `/compile` or `./gradlew classes` |
| Does the code satisfy Detekt? | `/style` or `./gradlew detekt` |
| Does behavior work? | `/test` or `./gradlew test` |
| Is the server ready for integration? | `/check` or `./gradlew check detekt` |
| Why did one test fail? | `/test-failure` |

The standard OpenCode commands use quiet, plain Gradle output to conserve
context. Failure diagnosis intentionally removes `--quiet` and adds
`--stacktrace`. Do not claim a check passed unless its command completed
successfully. If a check was not run or was blocked, report that explicitly.

When a test fails, preserve the first failure, identify the narrowest affected
module and test, rerun that test with `/test-failure`, and only then decide
whether a code change is needed.

## Architecture Rules

- Keep domain behavior in its owning module.
- Keep routes thin and delegate to services.
- Resolve production dependencies through Koin in integration tests.
- Preserve the keyed game lock around game mutations.
- Use kotlinx serialization for public protocol data.
- Treat event delivery as in-process and non-durable.

## Simulation Tests

Simulation scenarios should normally exercise the production turn pipeline.
Use hand-authored state for focused mechanics and generated state for broader
world behavior. Prefer named players, realms, tiles, and entities over raw IDs.

The test fixtures support both:

- Direct execution through the Koin-resolved `TurnService`.
- Higher-level execution through `GameService.create` and `submitTurn`.

Do not add ArangoDB setup or requirements for current server tests; it is not
part of the active simulation path yet.

## Architecture Reference

This is the backend architecture reference for agents and contributors. Prefer
existing patterns here over introducing new application-wide conventions.

## Runtime

- Kotlin on JVM, built with Gradle.
- Ktor with the Netty engine.
- Application entry point: `Application.module()` in `application`.
- Default bind address is `localhost:8080`; `HOST` overrides the host.
- JSON uses `kotlinx-serialization-json`. Jackson is only used by the ArangoDB
  client adapter.
- Koin is the dependency injection container.

## Modules

- `shared`: value types (`UserId`, `MatchId`, `GameId`), domain events,
  event-bus interfaces, common infrastructure, HTTP errors, and database
  abstractions.
- `identity`: users, passwords, sessions, one-time tokens, and authentication routes.
- `platform`: match lifecycle and match routes.
- `engine`: game lifecycle, simulation, turns, game state, and the game WebSocket.
- `application`: Ktor installation, composition, concrete infrastructure, and top-level routing.

Keep domain code in its owning module. Routes are module-owned, but are mounted
by `application`.

## Application Composition

`Application.module()` installs, in order: CORS, Koin, authentication,
call logging, content negotiation, Ktor-Plus parameter handling, OpenAPI,
WebSockets, and routing.

`application/plugins/DependencyInjection.kt` is the composition root. Each
feature module exposes `dependenciesX()` and `routingX()` setup functions.
Use interfaces in domain services and bind implementations in the module setup
instead of constructing infrastructure inside routes or domain objects.

## HTTP API

All HTTP and WebSocket routes are under `/api`:

- `/api/identity`: registration, login, logout, user changes, and one-time grant creation.
- `/api/platform`: match listing, creation, retrieval, deletion, joining, and game generation.
- `/api/engine`: game actions and the game WebSocket.
- `/api/api.json` and `/api/swagger`: generated API documentation.

Routes should remain thin: decode input, obtain authenticated properties, call a
service, and encode the response. Business rules belong in domain services,
aggregates, or validation classes.

## General Process Flow

Most application work follows this abstract path:

```text
transport request
  -> authentication and parameter decoding
  -> feature service
  -> aggregate/domain rules
  -> repository and/or domain event
  -> response or client notification
```

The transport layer should not own business state. It supplies trusted identity
and typed input to a service. The service coordinates the operation and is the
boundary for authorization, persistence, synchronization, and event emission.
Aggregates enforce invariants and state transitions; they should not know about
Ktor or raw transport objects.

Read operations generally load an aggregate, check the caller's visibility, and
return a snapshot or projection. Write operations load state, validate and
mutate it, then save it while holding the relevant keyed lock. A successful
write may also emit an event or produce a notification. Exceptions are
translated at the HTTP/WebSocket boundary into the public error or protocol
format.

Some workflows intentionally cross module boundaries asynchronously. For
example, game creation broadly works as follows:

```text
owner requests generation
  -> match validates ownership and state
  -> GameGenerationRequested event
  -> engine creates game and initial simulation state
  -> GameCreated event
  -> platform links the game to the match and activates it
```

Event handlers run independently from the initiating request. The initiating
operation can therefore finish before all downstream work is complete. Events
are coordination messages, not return values or transactions; handlers must
cope with missing state and the system currently provides no durable retry
semantics.

Deletion follows the same direction: deleting a match emits an event, and the
engine removes the associated game and simulation state when one exists.

## Game Simulation

The engine separates the game aggregate from the simulation state:

- The game aggregate owns participants and the turn barrier: each participant
  may submit once, and a turn is ready only after every participant has submitted.
- The simulation state is the mutable world at one turn. Broadly it contains
  realms, tiles, entities, and routes.
- The simulation service owns world generation, turn execution, state storage,
  and construction of client views.

### Game Creation

Creating a game allocates its identity and participant set, generates an initial
world, and stores both the game metadata and simulation state. World generation
is an ordered set of passes. The current broad phases are terrain, realm setup,
and player spawn placement. Generation passes share a generation context and
build the initial mutable game-state context.

### Turn Lifecycle

The conceptual turn pipeline is:

```text
player commands
  -> validate ownership and one submission per player
  -> wait until all players have submitted
  -> collect and deterministically order commands
  -> execute command handlers
  -> run ordered game systems
  -> evaluate future triggers/hooks
  -> increment turn
  -> persist state
  -> build and send player views
```

Commands are intent, not direct state mutations. A command handler validates the
requested action against the current state and applies the resulting change.
Common rules that affect the whole world belong in ordered systems; system order
is part of simulation behavior and must remain explicit. Trigger processing is a
planned stage and should consume simulation state and any turn-local events
rather than introduce transport-side side effects.

The entire turn is serialized per game using a keyed mutex. This prevents
concurrent submissions from observing or modifying the same game between
validation, execution, and persistence. Do not bypass that boundary for new
game mutations.

### Player Views

The stored simulation state is not sent directly to clients. A player-state
builder creates a projection for a specific player, applying visibility and
redaction rules. Undiscovered world data is hidden, while discovered or
controlled areas expose progressively more information. The same projection
step also exposes derived action availability, such as valid construction
locations.

On connection, the player receives an initial projection. After a completed
turn, projections are rebuilt for currently connected players and sent through
the notification service. The simulation therefore remains authoritative and
client messages are never trusted as state snapshots.

## Authentication

Authentication is bearer-token based and configured in `Authentication.kt`:

- `user-session`: normal API authentication using a session token.
- `user-ott-websocket`: one-time token authentication for game WebSockets.
  The token is accepted through the `token` query parameter because WebSocket
  clients cannot reliably set the normal authorization header.

Successful authentication creates `UserPrincipal`. Ktor-Plus injects its
`userId` or token into route parameters annotated with `@AuthenticatedUserId`
and `@AuthenticatedToken`; do not read authorization headers directly in
feature code.

One-time tokens are consumed and deleted during authentication.

## Domain Events

Cross-module workflows use domain events rather than direct feature coupling.
Events are declared in `shared/events`, emitted through `WritableEventBus`, and
handled by subscribers using `ReadableEventBus`.

The application provides one in-memory `SharedFlow` event bus for the whole
process. It has no replay and a bounded extra buffer. Event handlers in
`platform` and `engine` are registered as eager Koin singletons so they start
subscribing during application startup.

Events are in-process only: they are not durable, replayable, or distributed.
Do not assume delivery after a process restart.

## State and Persistence

The active repositories for users, sessions, one-time grants, matches, games,
and game state are in-memory implementations. Restarting the server loses all
runtime state.

`shared/arangodb` contains an asynchronous ArangoDB adapter and common database
types, but it is not currently wired as the production repository
implementation. Any persistence migration must preserve the repository
interfaces and explicitly address event durability and WebSocket state.

## Game WebSocket

The game socket is `/api/engine/game/{gameId}` and requires the one-time-token
authentication scheme. A connection carries:

- `gameId` from the path.
- `userId` from the authenticated principal.

Client messages are a sealed, serializable protocol. Currently, the client can
submit a list of player commands in `SubmitTurn`. Server game-state updates use
`ServerGameMessage.GameState`.

The engine owns connection lookup and notifications through the shared
`WebSocketContext`. Game services must not manage raw Ktor sessions directly.

## Serialization and Errors

- Public DTOs and protocol messages use `@Serializable` and kotlinx serialization.
- `UserId`, `MatchId`, `GameId`, and `SessionToken` use Ktor-Plus parameter
  transcoders for route parameters.
- HTTP failures use the serializable `HttpErrorResponse` shape: `status`,
  `errorCode`, `title`, `detail`, and optional `context`.
- Keep error codes machine-readable and stable; human-readable text may be
  changed independently.

## Concurrency and Boundaries

Services and repositories are injected as Koin singletons unless there is a
specific reason otherwise. Shared mutable state must be protected by the
existing domain locking/concurrency mechanisms; do not add ad-hoc global
state. Coroutines are the normal execution model, and suspend boundaries
should be preserved through routes, services, repositories, and event handlers.

## Tests and Verification

Tests use Kotest with the JUnit Platform and are colocated in each module.
Module test scopes create isolated Koin graphs and commonly replace production
dependencies with test implementations.

Detekt is auto-correcting and failure-enforcing. New public service interfaces,
domain events, and error types should have minimal KDoc.
