# Local Development

## Prerequisites

- Java 21
- Node.js 20+
- Docker Desktop or compatible Docker runtime

## Start PostgreSQL

From the repository root:

```bash
docker compose up -d
```

This starts a PostgreSQL instance on `localhost:5432` with:

- database: `aetherengine`
- user: `aetherengine`
- password: `aetherengine`

## Run the Backend

```bash
cd aetherengine-server
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows:

```powershell
cd aetherengine-server
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

Useful endpoints once the app is running:

- `GET /actuator/health`
- `GET /actuator/metrics`
- `GET /api/v1/sessions/active`
- `GET /api/v1/telemetry/overview`
- `POST /api/v1/sessions/{sessionId}/join`
- `POST /api/v1/sessions/{sessionId}/leave`
- `POST /api/v1/sessions/{sessionId}/events`
- `GET /api/v1/sessions/{sessionId}/events`
- `POST /api/v1/sessions/{sessionId}/simulator/runs`

## Run the Dashboard

```bash
cd aetherengine-dashboard
npm install
npm run dev
```

The dashboard runs on `http://localhost:5173` by default.

## Current Slice Notes

- the backend now supports session creation, active session listing, session detail, and basic telemetry
- the backend now supports session join and leave with in-memory player presence
- the backend now supports publishing session game events and inspecting recent event history
- lightweight event metadata is persisted in PostgreSQL for inspection
- successful event publishes are broadcast to `/topic/sessions/{sessionId}/events`
- the backend now supports local simulator runs against an existing session
- simulator runs join temporary local players, publish bursts, and then leave the session
- session and overview telemetry now include event counts plus average, p95, and p99 latency snapshots
- live session telemetry snapshots are broadcast to `/topic/sessions/{sessionId}/telemetry`
- live overview telemetry snapshots are broadcast to `/topic/telemetry/overview`
- the dashboard now fetches sessions and session detail from the real backend REST API
- the dashboard can join and leave the selected session from the detail panel
- the dashboard event feed loads recent events from the backend and appends new ones through WebSocket
- the dashboard can trigger a local simulator run from the selected session detail panel
- the dashboard session detail telemetry stays current through a focused WebSocket subscription
- the sessions list row for the selected session and the overview cards now refresh without a manual reload
- the backend seeds demo sessions when run with the `dev` profile
- player presence is reset if the backend restarts because it is not persisted yet

## Event Feed Notes

- the dashboard uses `ws://localhost:8080/ws` by default for the STOMP connection
- only the session detail event feed, session detail telemetry, and overview cards use WebSocket in the current MVP slice
- event persistence is intentionally inspection-oriented rather than a full replay system
- simulator telemetry is in-memory for the current process lifetime and is not persisted across restarts

## Backend Test Command

```bash
cd aetherengine-server
./mvnw test
```

## Dashboard Build Command

```bash
cd aetherengine-dashboard
npm run build
```
