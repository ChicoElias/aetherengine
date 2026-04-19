# Contributing to AetherEngine

Thanks for considering a contribution.

AetherEngine aims to stay approachable for first-time contributors while still holding a professional engineering bar. The best contributions improve clarity, developer experience, and MVP credibility without adding unnecessary complexity.

## Core Expectations

- prefer small, reviewable pull requests
- keep the modular monolith boundaries clear
- optimize for readability before cleverness
- preserve local developer experience
- update docs when behavior, architecture, or setup changes

## Before You Start

Please read:

- [README.md](README.md)
- [docs/product/vision.md](docs/product/vision.md)
- [docs/architecture/overview.md](docs/architecture/overview.md)
- [docs/guides/local-development.md](docs/guides/local-development.md)

These documents capture the project's intended scope and help avoid accidental feature drift.

## Development Workflow

1. create a branch from `main`
2. keep the change scoped to one concern when possible
3. make sure the backend and dashboard still build cleanly
4. update docs if developer-facing or user-facing behavior changed
5. open a pull request with enough context for a reviewer to evaluate it quickly

## Local Checks

Backend:

```bash
cd aetherengine-server
./mvnw test
```

Dashboard:

```bash
cd aetherengine-dashboard
npm install
npm run build
```

## Coding Guidelines

- use descriptive names
- avoid introducing heavy abstractions too early
- keep `room` and `session` semantics lightweight in the MVP
- keep realtime behavior observable and easy to reason about
- prefer explicit interfaces at module edges when they improve ownership
- treat simulator and telemetry paths as first-class developer tooling, not one-off demos

## Documentation Guidelines

Please update docs when any of the following changes:

- setup steps
- API or WebSocket surface
- dashboard behavior
- architectural boundaries
- known MVP constraints

If a change would surprise a new contributor, it probably deserves a doc update.

## Pull Request Guidance

A strong pull request usually includes:

- what problem it solves
- the chosen approach
- tradeoffs or intentionally deferred work
- validation performed
- screenshots or short API examples when UI or behavior changed

Use the pull request template to keep this lightweight and consistent.

## Scope Guidance

Good contribution areas:

- documentation improvements
- bug fixes
- local developer experience improvements
- dashboard clarity improvements
- test coverage for implemented behavior
- incremental simulator, telemetry, or session management refinements

Changes that need especially careful discussion first:

- scope changes that move the project toward matchmaking or distributed orchestration
- major architecture changes
- security/authentication models
- replay, delivery-guarantee, or event-sourcing expansions

## Communication

Please be respectful, curious, and constructive. We want the repository to feel welcoming to both newcomers and experienced backend engineers.
