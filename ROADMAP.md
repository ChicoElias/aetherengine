# Roadmap

This roadmap tracks the project at a feature-group level rather than as a promise of exact dates.

## Current Status

The current public MVP foundation is in place:

- session creation, listing, and inspection
- player join and leave with in-memory presence
- game event publish, inspection, and broadcast
- event and latency telemetry through REST
- local simulator runs against an existing session
- live dashboard visibility for events and telemetry

## Completed Foundation Work

### Foundation

- monorepo layout for backend, dashboard, and docs
- Spring Boot backend bootstrap
- React dashboard bootstrap
- Docker Compose for local PostgreSQL
- CI for backend and dashboard validation
- day-one contributor and architecture docs

### Session Management MVP

- create room and session
- list active sessions
- inspect session details
- keep room/session semantics intentionally lightweight

### Presence and Realtime Flow

- join session
- leave session
- in-memory connection registry
- focused WebSocket push for session events and telemetry

### Event and Telemetry MVP

- publish game events
- inspect recent session events
- lightweight event metadata persistence
- event counts and latency telemetry
- live dashboard event feed and telemetry refresh

### Simulator MVP

- local session-targeted simulator runs
- Java 21 Virtual Threads for concurrent local publishing
- simulator traffic flowing through the real event path

## Near-Term Polish

These are strong next candidates for OSS/publication quality:

- richer API reference examples
- README screenshots and short demo GIF
- optional websocket/integration coverage improvements
- contributor onboarding refinements
- issue templates and release notes habits

## Intentionally Deferred

The following are explicitly out of MVP scope for now:

- matchmaking
- rollback netcode
- anti-cheat
- replay infrastructure
- delivery guarantees
- distributed load generation
- cross-region orchestration

## Guiding Principle

The roadmap favors a believable, inspectable, locally runnable multiplayer backend toolkit over broad platform claims.
