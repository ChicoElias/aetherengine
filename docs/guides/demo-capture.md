# Demo Capture Guide

This guide describes the recommended screenshots and GIFs to capture before publishing AetherEngine more broadly.

## Asset Goals

The repository page should quickly communicate:

- what the dashboard looks like
- what a session detail view looks like during live activity
- that the simulator can drive visible telemetry changes

## Recommended Static Screenshots

### 1. Dashboard Overview

Capture the left panel with:

- several active sessions
- overview telemetry cards populated
- one session selected

This should show that the project has both operational visibility and usable session state.

Suggested filename:

- `docs/assets/dashboard-overview.png`

### 2. Session Detail

Capture the right panel with:

- session metadata visible
- telemetry cards populated
- recent events visible
- the simulator section visible

Suggested filename:

- `docs/assets/session-detail.png`

### 3. Simulator Result

Capture a post-run state that shows:

- a recent simulator run summary
- increased published event count
- a populated event feed

Suggested filename:

- `docs/assets/simulator-result.png`

## Recommended GIF

Create one short GIF, around 8 to 15 seconds, showing:

1. selecting a session
2. starting the simulator
3. event feed updating live
4. telemetry cards changing
5. overview cards reflecting the run

Suggested filename:

- `docs/assets/simulator-live.gif`

## Capture Tips

- use the `dev` profile so seeded sessions are available
- keep browser zoom consistent across captures
- prefer a clean browser window without unrelated tabs or bookmarks
- use stable sample values so screenshots match the README narrative
- avoid oversized GIFs; optimize for GitHub page loading

## Suggested README Placement

Once assets exist, place them in this order:

1. one hero screenshot near the top of the README
2. one short GIF after the quickstart or MVP section
3. optional additional screenshots near the architecture or dashboard section

## Suggested Demo Flow

For a clean recording:

1. start PostgreSQL with Docker Compose
2. run the backend with the `dev` profile
3. run the dashboard
4. select a seeded session
5. join as a player
6. start the simulator with a small burst
7. let the event feed and telemetry update live
