# API Scope

This document captures the current implemented MVP surface.

## REST

### Rooms and Sessions

- `POST /api/v1/sessions` implemented
- `GET /api/v1/sessions/active` implemented
- `GET /api/v1/sessions/{sessionId}` implemented

### Player Presence

- `POST /api/v1/sessions/{sessionId}/join` implemented
- `POST /api/v1/sessions/{sessionId}/leave` implemented

### Events

- `POST /api/v1/sessions/{sessionId}/events` implemented
- `GET /api/v1/sessions/{sessionId}/events` implemented

### Telemetry

- `GET /api/v1/sessions/{sessionId}/telemetry` implemented
- `GET /api/v1/telemetry/overview` implemented

### Simulator

- `POST /api/v1/sessions/{sessionId}/simulator/runs` implemented

## WebSocket Topics

- `/topic/sessions/{sessionId}/events` implemented
- `/topic/sessions/{sessionId}/telemetry` implemented
- `/topic/telemetry/overview` implemented

## Scope Notes

- room and session semantics stay lightweight in the first iteration
- the event stream remains implicit in the MVP rather than exposed as a separate heavy abstraction
- security is intentionally minimal until authenticated multi-tenant behavior becomes necessary
- player presence is ephemeral and in-memory in the current MVP slice
- event persistence stores pragmatic inspection metadata and raw payload JSON rather than a full replay log
- simulator execution is local-only and session-scoped in the current MVP slice
- live telemetry push is limited to selected session detail updates plus lightweight overview updates in the current MVP slice
