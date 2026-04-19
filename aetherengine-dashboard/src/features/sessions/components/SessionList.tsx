import type { DashboardSession } from "../../../app/types";

interface SessionListProps {
  sessions: DashboardSession[];
  selectedSessionId: string | null;
  onSelect: (session: DashboardSession) => void;
}

export function SessionList({ sessions, selectedSessionId, onSelect }: SessionListProps) {
  if (sessions.length === 0) {
    return <div className="empty-state">No sessions available yet.</div>;
  }

  return (
    <div className="session-list">
      {sessions.map((session) => {
        const active = session.sessionId === selectedSessionId;

        return (
          <button
            key={session.sessionId}
            type="button"
            className={`session-card${active ? " session-card--active" : ""}`}
            onClick={() => onSelect(session)}
          >
            <strong>{session.sessionId}</strong>
            <div className="session-card__meta">
              <span>Room: {session.roomName}</span>
              <span>Lifecycle: {session.lifecycle}</span>
              <span>
                Players: {session.connectedPlayers}/{session.maxPlayers}
              </span>
            </div>
          </button>
        );
      })}
    </div>
  );
}
