# AetherEngine

AetherEngine is an open-source real-time multiplayer session orchestration and telemetry toolkit for modern game backends.

It gives teams a clean local foundation for:

- creating and inspecting session-based multiplayer rooms
- tracking player presence
- publishing and broadcasting game events
- observing event throughput and latency
- simulating concurrent local clients against a real session

## Why AetherEngine

Many multiplayer backend projects need the same early building blocks before they need large-scale infrastructure:

- a session-centric control plane
- a simple realtime event path
- visibility into player presence and event health
- a dashboard that makes the system legible during development
- a way to generate local traffic without writing one-off test harnesses

AetherEngine focuses on that space. It aims to be understandable, cloneable, and credible rather than over-claiming scale.

## What It Is

- a modular monolith built with Java 21 and Spring Boot
- a REST + WebSocket toolkit for room/session-oriented multiplayer backends
- a telemetry-aware local development platform
- a React dashboard for live inspection
- a backend-driven simulator for burst and loop event generation

## What It Is Not

- a workflow engine
- a healthcare rebrand
- a matchmaking platform
- a rollback netcode framework
- an anti-cheat system
- a cross-region orchestration layer
- a distributed load-testing product

## Current MVP

The implemented MVP currently supports:

1. create a room and session in one request
2. list active sessions
3. inspect a session
4. join and leave a session with in-memory player presence
5. publish game events into a session
6. inspect recent session events
7. broadcast session events over WebSocket
8. run a local simulator against an existing session
9. inspect event and latency telemetry through REST
10. view live telemetry and event activity in the dashboard

## Repository Layout

```text
.
|-- aetherengine-dashboard/
|-- aetherengine-server/
|-- docs/
|-- .github/
`-- docker-compose.yml
```

- `aetherengine-server`: Java 21 + Spring Boot backend
- `aetherengine-dashboard`: React + TypeScript + Vite operational dashboard
- `docs`: product, architecture, development, and API reference material

## Tech Stack

- Java 21
- Spring Boot 3.4
- Spring WebSocket + STOMP
- Spring Actuator + Micrometer
- PostgreSQL + Flyway
- Docker Compose
- React
- TypeScript
- Vite

## Quickstart

### Prerequisites

- Java 21
- Node.js 20+
- Docker Desktop or a compatible Docker runtime

### 1. Start PostgreSQL

```bash
docker compose up -d
```

This starts PostgreSQL on `localhost:5432` with:

- database: `aetherengine`
- username: `aetherengine`
- password: `aetherengine`

### 2. Run the backend

The `dev` profile seeds demo sessions so the dashboard is useful immediately.

```bash
cd aetherengine-server
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows:

```powershell
cd aetherengine-server
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

Backend defaults:

- base URL: `http://localhost:8080`
- STOMP endpoint: `ws://localhost:8080/ws`
- health endpoint: `http://localhost:8080/actuator/health`

### 3. Run the dashboard

```bash
cd aetherengine-dashboard
npm install
npm run dev
```

Dashboard default:

- URL: `http://localhost:5173`

### 4. Verify the stack

Once everything is running:

1. open the dashboard
2. select a seeded session or create a new one
3. join the session as a player
4. run the local simulator
5. watch events, player counts, and latency telemetry update live

## API and WebSocket Surface

### REST endpoints

- `POST /api/v1/sessions`
- `GET /api/v1/sessions/active`
- `GET /api/v1/sessions/{sessionId}`
- `POST /api/v1/sessions/{sessionId}/join`
- `POST /api/v1/sessions/{sessionId}/leave`
- `POST /api/v1/sessions/{sessionId}/events`
- `GET /api/v1/sessions/{sessionId}/events`
- `GET /api/v1/sessions/{sessionId}/telemetry`
- `POST /api/v1/sessions/{sessionId}/simulator/runs`
- `GET /api/v1/telemetry/overview`

### WebSocket topics

- `/topic/sessions/{sessionId}/events`
- `/topic/sessions/{sessionId}/telemetry`
- `/topic/telemetry/overview`

## Architecture Snapshot

- room/session semantics are intentionally lightweight
- session is the primary operational unit
- player presence is in-memory for the current MVP
- event persistence is inspection-oriented rather than full event sourcing
- the simulator exercises the same join and publish paths as normal traffic
- live dashboard sync is intentionally narrow: selected session detail plus lightweight overview telemetry

## Screenshots and Demo Assets

Publication-ready screenshots and GIFs are not committed yet, but the recommended capture plan is documented here:

- [Screenshot and demo capture guide](docs/guides/demo-capture.md)

Suggested eventual README assets:

- dashboard overview screenshot
- session detail screenshot
- simulator run GIF

## Documentation

- [Product vision](docs/product/vision.md)
- [Architecture overview](docs/architecture/overview.md)
- [Local development guide](docs/guides/local-development.md)
- [Demo capture guide](docs/guides/demo-capture.md)
- [API scope](docs/reference/api-scope.md)
- [Roadmap](ROADMAP.md)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)

## OSS Status

The repository is now in strong MVP/publication-prep shape:

- backend and dashboard build cleanly
- CI validates both halves of the monorepo
- the MVP is demoable locally
- docs describe the implemented system rather than a speculative one

Remaining work is mostly presentation and release hygiene rather than missing core MVP behavior.

## Contributing

Contributions are welcome. Start with [CONTRIBUTING.md](CONTRIBUTING.md).

## License

This project is licensed under the [MIT License](LICENSE).
