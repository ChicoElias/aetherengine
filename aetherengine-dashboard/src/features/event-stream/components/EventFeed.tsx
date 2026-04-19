import type { EventFeedItem } from "../../../app/types";

interface EventFeedProps {
  events: EventFeedItem[];
}

export function EventFeed({ events }: EventFeedProps) {
  return (
    <div>
      <h3>Recent events</h3>
      {events.length === 0 ? (
        <div className="empty-state">No events have been published for this session yet.</div>
      ) : (
        <div className="event-feed">
          {events.map((event) => (
            <div key={event.eventId} className="event-row">
              <div className="event-row__meta">
                <span>{event.type}</span>
                <span>{formatDate(event.occurredAt)}</span>
              </div>
              <div>Player: {event.playerId ?? "system"}</div>
              <code>{event.payloadSummary}</code>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

function formatDate(value: string): string {
  return new Date(value).toLocaleString();
}
