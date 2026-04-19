export type SessionLifecycle = "CREATED" | "ACTIVE" | "ENDED";

export interface DashboardSession {
  sessionId: string;
  roomId: string;
  roomName: string;
  maxPlayers: number;
  lifecycle: SessionLifecycle;
  connectedPlayers: number;
  createdAt: string;
}

export interface SessionDetail extends DashboardSession {
  startedAt: string | null;
  endedAt: string | null;
}

export interface SessionTelemetry {
  sessionId: string;
  activeSessions: number;
  connectedPlayers: number;
  roomCapacity: number;
  availableSlots: number;
  publishedEvents: number;
  failedEvents: number;
  averageEventLatencyMs: number;
  p95EventLatencyMs: number;
  p99EventLatencyMs: number;
  capturedAt: string;
}

export interface TelemetryOverview {
  activeSessions: number;
  activeRooms: number;
  connectedPlayers: number;
  totalCapacity: number;
  publishedEvents: number;
  failedEvents: number;
  averageEventLatencyMs: number;
  p95EventLatencyMs: number;
  p99EventLatencyMs: number;
}

export interface CreateSessionPayload {
  roomName: string;
  maxPlayers: number;
}

export interface JoinSessionPayload {
  displayName: string;
}

export interface LeaveSessionPayload {
  connectionId: string;
}

export interface JoinedPlayerConnection {
  connectionId: string;
  playerId: string;
  displayName: string;
  sessionId: string;
  state: "CONNECTED" | "DISCONNECTED";
  connectedAt: string;
  lastSeenAt: string;
}

export interface EventFeedItem {
  eventId: string;
  type: string;
  playerId: string | null;
  occurredAt: string;
  payloadSummary: string;
}

export interface RunSimulatorPayload {
  simulatedPlayers: number;
  totalEvents: number;
  burstSize?: number;
  burstIntervalMs?: number;
  eventType?: string;
}

export interface SimulatorRunResult {
  runId: string;
  sessionId: string;
  simulatedPlayers: number;
  requestedEvents: number;
  burstSize: number;
  burstIntervalMs: number;
  eventType: string;
  publishedEvents: number;
  failedEvents: number;
  startedAt: string;
  completedAt: string;
  durationMs: number;
}
