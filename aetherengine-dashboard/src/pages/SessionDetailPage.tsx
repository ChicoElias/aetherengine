import { useState, type FormEvent } from "react";
import type {
  EventFeedItem,
  JoinedPlayerConnection,
  JoinSessionPayload,
  RunSimulatorPayload,
  SessionDetail,
  SessionTelemetry,
  SimulatorRunResult
} from "../app/types";
import { EventFeed } from "../features/event-stream/components/EventFeed";
import { TelemetryCards } from "../features/telemetry/components/TelemetryCards";

interface SessionDetailPageProps {
  session: SessionDetail | null;
  telemetry?: SessionTelemetry;
  events: EventFeedItem[];
  isLoading: boolean;
  isPresenceActionLoading: boolean;
  isSimulatorActionLoading: boolean;
  joinedConnection: JoinedPlayerConnection | null;
  simulatorResult: SimulatorRunResult | null;
  onJoinSession: (sessionId: string, payload: JoinSessionPayload) => Promise<void>;
  onLeaveSession: (sessionId: string) => Promise<void>;
  onRunSimulator: (sessionId: string, payload: RunSimulatorPayload) => Promise<void>;
  error: string | null;
}

export function SessionDetailPage({
  session,
  telemetry,
  events,
  isLoading,
  isPresenceActionLoading,
  isSimulatorActionLoading,
  joinedConnection,
  simulatorResult,
  onJoinSession,
  onLeaveSession,
  onRunSimulator,
  error
}: SessionDetailPageProps) {
  const [displayName, setDisplayName] = useState("");
  const [simulatedPlayers, setSimulatedPlayers] = useState("3");
  const [totalEvents, setTotalEvents] = useState("24");
  const [burstSize, setBurstSize] = useState("6");
  const [burstIntervalMs, setBurstIntervalMs] = useState("0");
  const [eventType, setEventType] = useState("simulator.pulse");

  if (isLoading) {
    return (
      <section className="panel">
        <div className="empty-state">Loading session detail...</div>
      </section>
    );
  }

  if (error) {
    return (
      <section className="panel">
        <div className="error-banner">{error}</div>
      </section>
    );
  }

  if (!session) {
    return (
      <section className="panel">
        <div className="empty-state">Select a session to inspect telemetry and recent events.</div>
      </section>
    );
  }

  return (
    <section className="panel detail-layout">
      <div>
        <h2>Session detail</h2>
        <div className="presence-panel">
          {joinedConnection ? (
            <div className="presence-card">
              <div>
                <span className="detail-item__label">Joined as</span>
                <strong>{joinedConnection.displayName}</strong>
              </div>
              <button
                className="secondary-button"
                type="button"
                disabled={isPresenceActionLoading}
                onClick={() => void onLeaveSession(session.sessionId)}
              >
                {isPresenceActionLoading ? "Leaving..." : "Leave session"}
              </button>
            </div>
          ) : (
            <form
              className="stack"
              onSubmit={(event) => void handleJoinSubmit(event, session.sessionId, displayName, onJoinSession, setDisplayName)}
            >
              <label className="input-group">
                <span>Join as player</span>
                <input
                  className="text-input"
                  value={displayName}
                  onChange={(nextEvent) => setDisplayName(nextEvent.target.value)}
                  placeholder="Player One"
                  maxLength={40}
                  required
                />
              </label>
              <button className="primary-button" type="submit" disabled={isPresenceActionLoading}>
                {isPresenceActionLoading ? "Joining..." : "Join session"}
              </button>
            </form>
          )}
        </div>
        <div className="detail-grid">
          <div className="detail-item">
            <span className="detail-item__label">Session ID</span>
            <strong>{session.sessionId}</strong>
          </div>
          <div className="detail-item">
            <span className="detail-item__label">Room ID</span>
            <strong>{session.roomId}</strong>
          </div>
          <div className="detail-item">
            <span className="detail-item__label">Room name</span>
            <strong>{session.roomName}</strong>
          </div>
          <div className="detail-item">
            <span className="detail-item__label">Connected Players</span>
            <strong>{session.connectedPlayers}</strong>
          </div>
          <div className="detail-item">
            <span className="detail-item__label">Lifecycle</span>
            <strong>{session.lifecycle}</strong>
          </div>
          <div className="detail-item">
            <span className="detail-item__label">Capacity</span>
            <strong>{session.maxPlayers}</strong>
          </div>
          <div className="detail-item">
            <span className="detail-item__label">Created at</span>
            <strong>{formatDate(session.createdAt)}</strong>
          </div>
        </div>
      </div>

      <TelemetryCards telemetry={telemetry} />
      <div className="panel panel--nested">
        <h3>Local simulator</h3>
        <p className="panel-copy">
          Join this session with lightweight local clients and publish a controlled burst through the real event pipeline.
        </p>
        <form
          className="stack"
          onSubmit={(event) => void handleSimulatorSubmit(
            event,
            session.sessionId,
            {
              simulatedPlayers,
              totalEvents,
              burstSize,
              burstIntervalMs,
              eventType
            },
            onRunSimulator
          )}
        >
          <div className="form-grid">
            <label className="input-group">
              <span>Simulated players</span>
              <input
                className="text-input"
                type="number"
                min={1}
                max={64}
                value={simulatedPlayers}
                onChange={(event) => setSimulatedPlayers(event.target.value)}
                required
              />
            </label>
            <label className="input-group">
              <span>Total events</span>
              <input
                className="text-input"
                type="number"
                min={1}
                max={10000}
                value={totalEvents}
                onChange={(event) => setTotalEvents(event.target.value)}
                required
              />
            </label>
            <label className="input-group">
              <span>Burst size</span>
              <input
                className="text-input"
                type="number"
                min={1}
                max={1000}
                value={burstSize}
                onChange={(event) => setBurstSize(event.target.value)}
                required
              />
            </label>
            <label className="input-group">
              <span>Burst interval (ms)</span>
              <input
                className="text-input"
                type="number"
                min={0}
                max={5000}
                value={burstIntervalMs}
                onChange={(event) => setBurstIntervalMs(event.target.value)}
                required
              />
            </label>
          </div>
          <label className="input-group">
            <span>Event type</span>
            <input
              className="text-input"
              value={eventType}
              onChange={(event) => setEventType(event.target.value)}
              maxLength={80}
              placeholder="simulator.pulse"
            />
          </label>
          <button className="primary-button" type="submit" disabled={isSimulatorActionLoading}>
            {isSimulatorActionLoading ? "Running simulator..." : "Run local simulator"}
          </button>
        </form>

        {simulatorResult ? (
          <div className="simulator-result">
            <div className="detail-item">
              <span className="detail-item__label">Last run</span>
              <strong>{simulatorResult.runId}</strong>
            </div>
            <div className="detail-grid">
              <div className="detail-item">
                <span className="detail-item__label">Published events</span>
                <strong>{simulatorResult.publishedEvents}</strong>
              </div>
              <div className="detail-item">
                <span className="detail-item__label">Failed events</span>
                <strong>{simulatorResult.failedEvents}</strong>
              </div>
              <div className="detail-item">
                <span className="detail-item__label">Duration</span>
                <strong>{formatDuration(simulatorResult.durationMs)}</strong>
              </div>
              <div className="detail-item">
                <span className="detail-item__label">Completed at</span>
                <strong>{formatDate(simulatorResult.completedAt)}</strong>
              </div>
            </div>
          </div>
        ) : null}
      </div>
      <EventFeed events={events} />
    </section>
  );
}

function formatDate(value: string): string {
  return new Date(value).toLocaleString();
}

function formatDuration(durationMs: number): string {
  if (durationMs < 1000) {
    return `${durationMs} ms`;
  }

  return `${(durationMs / 1000).toFixed(2)} s`;
}

async function handleJoinSubmit(
  event: FormEvent<HTMLFormElement>,
  sessionId: string,
  displayName: string,
  onJoinSession: (sessionId: string, payload: JoinSessionPayload) => Promise<void>,
  resetDisplayName: (value: string) => void
) {
  event.preventDefault();
  await onJoinSession(sessionId, { displayName: displayName.trim() });
  resetDisplayName("");
}

async function handleSimulatorSubmit(
  event: FormEvent<HTMLFormElement>,
  sessionId: string,
  values: {
    simulatedPlayers: string;
    totalEvents: string;
    burstSize: string;
    burstIntervalMs: string;
    eventType: string;
  },
  onRunSimulator: (sessionId: string, payload: RunSimulatorPayload) => Promise<void>
) {
  event.preventDefault();
  await onRunSimulator(sessionId, {
    simulatedPlayers: Number(values.simulatedPlayers),
    totalEvents: Number(values.totalEvents),
    burstSize: Number(values.burstSize),
    burstIntervalMs: Number(values.burstIntervalMs),
    eventType: values.eventType.trim()
  });
}
