import { useState, type FormEvent } from "react";
import type { CreateSessionPayload, DashboardSession, TelemetryOverview } from "../app/types";
import { SessionList } from "../features/sessions/components/SessionList";

interface SessionsPageProps {
  sessions: DashboardSession[];
  overview?: TelemetryOverview;
  selectedSessionId: string | null;
  isLoading: boolean;
  error: string | null;
  onSelect: (session: DashboardSession) => void;
  onCreateSession: (payload: CreateSessionPayload) => Promise<void>;
}

export function SessionsPage({
  sessions,
  overview,
  selectedSessionId,
  isLoading,
  error,
  onSelect,
  onCreateSession
}: SessionsPageProps) {
  const [roomName, setRoomName] = useState("");
  const [maxPlayers, setMaxPlayers] = useState("8");
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setIsSubmitting(true);

    try {
      await onCreateSession({
        roomName: roomName.trim(),
        maxPlayers: Number(maxPlayers)
      });
      setRoomName("");
      setMaxPlayers("8");
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="panel">
      <h2>Active sessions</h2>
      <p>Create a room and session together, then inspect the active session state from the right panel.</p>

      <form className="stack" onSubmit={handleSubmit}>
        <div className="form-grid">
          <label className="input-group">
            <span>Room name</span>
            <input
              className="text-input"
              value={roomName}
              onChange={(event) => setRoomName(event.target.value)}
              placeholder="Arena Alpha"
              required
            />
          </label>
          <label className="input-group">
            <span>Max players</span>
            <input
              className="text-input"
              type="number"
              min={1}
              max={128}
              value={maxPlayers}
              onChange={(event) => setMaxPlayers(event.target.value)}
              required
            />
          </label>
        </div>
        <button className="primary-button" type="submit" disabled={isSubmitting}>
          {isSubmitting ? "Creating..." : "Create session"}
        </button>
      </form>

      {overview ? (
        <div className="overview-grid">
          {[
            { label: "Active sessions", value: overview.activeSessions },
            { label: "Active rooms", value: overview.activeRooms },
            { label: "Connected players", value: overview.connectedPlayers },
            { label: "Total capacity", value: overview.totalCapacity },
            { label: "Published events", value: overview.publishedEvents },
            { label: "Failed events", value: overview.failedEvents },
            { label: "Average latency", value: `${formatMetricValue(overview.averageEventLatencyMs)} ms` },
            { label: "P95 latency", value: `${formatMetricValue(overview.p95EventLatencyMs)} ms` },
            { label: "P99 latency", value: `${formatMetricValue(overview.p99EventLatencyMs)} ms` }
          ].map((item) => (
            <article key={item.label} className="telemetry-card">
              <div className="telemetry-card__label">{item.label}</div>
              <div className="telemetry-card__value">{item.value}</div>
            </article>
          ))}
        </div>
      ) : null}

      {error ? <div className="error-banner">{error}</div> : null}
      {isLoading ? <div className="empty-state">Loading active sessions...</div> : null}

      {!isLoading ? (
        <SessionList
          sessions={sessions}
          selectedSessionId={selectedSessionId}
          onSelect={onSelect}
        />
      ) : null}
    </section>
  );
}

function formatMetricValue(value: number): string {
  return Number.isInteger(value) ? String(value) : value.toFixed(2);
}
