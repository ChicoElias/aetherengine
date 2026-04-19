import type { SessionTelemetry } from "../../../app/types";

interface TelemetryCardsProps {
  telemetry?: SessionTelemetry;
}

const metrics = [
  { key: "activeSessions", label: "Active sessions", suffix: "" },
  { key: "connectedPlayers", label: "Players present", suffix: "" },
  { key: "roomCapacity", label: "Room capacity", suffix: "" },
  { key: "availableSlots", label: "Available slots", suffix: "" },
  { key: "publishedEvents", label: "Published events", suffix: "" },
  { key: "failedEvents", label: "Failed events", suffix: "" },
  { key: "averageEventLatencyMs", label: "Average latency", suffix: " ms" },
  { key: "p95EventLatencyMs", label: "P95 latency", suffix: " ms" },
  { key: "p99EventLatencyMs", label: "P99 latency", suffix: " ms" }
] as const;

export function TelemetryCards({ telemetry }: TelemetryCardsProps) {
  if (!telemetry) {
    return <div className="empty-state">Telemetry will appear here once a session is selected.</div>;
  }

  return (
    <div>
      <h3>Telemetry</h3>
      <div className="telemetry-grid">
        {metrics.map(({ key, label, suffix }) => (
          <article key={key} className="telemetry-card">
            <div className="telemetry-card__label">{label}</div>
            <div className="telemetry-card__value">
              {formatMetricValue(telemetry[key])}
              {suffix}
            </div>
          </article>
        ))}
      </div>
    </div>
  );
}

function formatMetricValue(value: number): string {
  return Number.isInteger(value) ? String(value) : value.toFixed(2);
}
