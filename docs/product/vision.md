# Product Vision

## What AetherEngine Is

AetherEngine is an open-source toolkit for teams building real-time multiplayer backends that need a clean foundation for:

- room and session orchestration
- player presence tracking
- event broadcast over WebSocket
- telemetry for local and early production-style environments
- simulator-driven local testing

## What AetherEngine Is Not

AetherEngine is not:

- a workflow engine
- a business-process abstraction layer
- a matchmaking service
- a rollback netcode implementation
- an anti-cheat platform
- a cross-region control plane

## MVP Focus

The MVP should stay simple, credible, and explainable:

1. create room and session
2. list active sessions
3. join and leave session
4. publish game events
5. broadcast session and room events over WebSocket
6. expose telemetry for sessions, players, throughput, latency, and failures
7. provide a lightweight live dashboard
8. provide a local simulator for concurrent clients

## Design Values

- readability over premature abstraction
- local developer experience over enterprise ceremony
- observability from the beginning
- realistic scope over inflated scale claims

