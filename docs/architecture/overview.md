# Architecture Overview

## Monorepo Shape

The repository is organized as a small monorepo:

- `aetherengine-server`: Spring Boot backend
- `aetherengine-dashboard`: React operational dashboard
- `docs`: product, architecture, and contributor documentation

## Backend Style

The backend is a modular monolith. Modules are grouped by product concern instead of technical layer alone.

Current core module areas:

- `session`
- `player`
- `gameevent`
- `telemetry`
- `simulator`

Shared runtime concerns live in:

- `platform`: Spring configuration, websocket wiring, persistence config, global errors
- `shared`: IDs and time abstractions

## Runtime Boundaries

- REST will be the control plane for room/session management and inspection
- WebSocket will be the realtime plane for live game event fan-out and telemetry updates
- PostgreSQL is the durable system of record for state that should survive restarts
- in-memory registries can be used for hot connection presence in the MVP
- the simulator is a backend-driven local load generator that exercises the same join and publish paths as normal traffic

## MVP Semantics

To keep the first iteration simple:

- a room is a lightweight container for a session
- a session is the primary operational unit
- event stream behavior is implicit and lightweight rather than a full event-sourcing subsystem
- security remains minimal or optional until the product surface justifies it
- player presence is tracked in memory for the MVP rather than persisted in PostgreSQL

## Dashboard Role

The dashboard is an operational companion app:

- active session overview
- session detail view
- live event feed
- live telemetry cards

The current dashboard behavior is intentionally narrow and real:

- the sessions page loads active sessions from the backend
- the detail panel loads session detail and telemetry from the backend
- the detail panel can join and leave a session as a local player
- the detail panel can trigger a local simulator run for the selected session
- the event feed loads recent session events from the backend REST API
- the event feed subscribes only to `/topic/sessions/{sessionId}/events` for live appends
- the telemetry cards subscribe to `/topic/sessions/{sessionId}/telemetry` for live session detail updates
- the left-side overview cards subscribe to `/topic/telemetry/overview`
- websocket usage stays focused on session detail events, session detail telemetry, and one lightweight overview stream rather than broader live page synchronization
