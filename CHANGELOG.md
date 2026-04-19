# Changelog

All notable changes to this project will be documented in this file.

The format is intentionally lightweight and follows a single unreleased section until the first tagged public release.

## [Unreleased]

### Added

- initial AetherEngine monorepo foundation
- Spring Boot backend bootstrap in `aetherengine-server`
- React + Vite dashboard bootstrap in `aetherengine-dashboard`
- local PostgreSQL Compose setup
- CI workflow for backend tests and dashboard build
- day-one product, architecture, and development docs
- first session management slice with create/list/detail endpoints
- basic session telemetry endpoints and dashboard integration
- join/leave session endpoints with in-memory player presence tracking
- dashboard join/leave controls and real player count refresh
- game event publish endpoint and recent session event inspection endpoint
- lightweight persisted event metadata for MVP event inspection
- session event WebSocket broadcast over `/topic/sessions/{sessionId}/events`
- dashboard event feed backed by REST history plus focused WebSocket updates
- local simulator run endpoint for session-targeted burst publishing
- event and latency telemetry surfaced in session detail and overview responses
- dashboard controls for running a local simulator against the selected session
- live session telemetry push over `/topic/sessions/{sessionId}/telemetry`
- dashboard session detail telemetry subscription for continuous updates during simulator and event activity
- live overview telemetry push over `/topic/telemetry/overview`
- dashboard sessions list and overview cards refreshing without manual reload during local activity

### Documentation

- clarified project positioning and MVP scope
- improved quickstart and local development guidance
- added demo capture guidance for screenshots and GIFs
- tightened contributor-facing documentation for publication readiness
