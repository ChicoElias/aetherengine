import type {
  CreateSessionPayload,
  DashboardSession,
  EventFeedItem,
  JoinSessionPayload,
  JoinedPlayerConnection,
  LeaveSessionPayload,
  RunSimulatorPayload,
  SessionDetail,
  SessionTelemetry,
  SimulatorRunResult,
  TelemetryOverview
} from "../../app/types";
import { apiUrl, fetchJson, postJson } from "../../lib/http";

export function listActiveSessions(): Promise<DashboardSession[]> {
  return fetchJson<DashboardSession[]>(apiUrl("/api/v1/sessions/active"));
}

export function createSession(payload: CreateSessionPayload): Promise<SessionDetail> {
  return postJson<SessionDetail>("/api/v1/sessions", payload);
}

export function getSession(sessionId: string): Promise<SessionDetail> {
  return fetchJson<SessionDetail>(apiUrl(`/api/v1/sessions/${sessionId}`));
}

export function getSessionTelemetry(sessionId: string): Promise<SessionTelemetry> {
  return fetchJson<SessionTelemetry>(apiUrl(`/api/v1/sessions/${sessionId}/telemetry`));
}

export function getTelemetryOverview(): Promise<TelemetryOverview> {
  return fetchJson<TelemetryOverview>(apiUrl("/api/v1/telemetry/overview"));
}

export async function getRecentSessionEvents(sessionId: string, limit = 20): Promise<EventFeedItem[]> {
  const response = await fetchJson<
    Array<{
      eventId: string;
      type: string;
      playerId: string | null;
      payloadSummary: string;
      createdAt: string;
    }>
  >(apiUrl(`/api/v1/sessions/${sessionId}/events?limit=${limit}`));

  return response.map((event) => ({
    eventId: event.eventId,
    type: event.type,
    playerId: event.playerId,
    payloadSummary: event.payloadSummary,
    occurredAt: event.createdAt
  }));
}

export function joinSession(sessionId: string, payload: JoinSessionPayload): Promise<JoinedPlayerConnection> {
  return postJson<JoinedPlayerConnection>(`/api/v1/sessions/${sessionId}/join`, payload);
}

export async function leaveSession(sessionId: string, payload: LeaveSessionPayload): Promise<void> {
  await postJson<void>(`/api/v1/sessions/${sessionId}/leave`, payload);
}

export function runSessionSimulator(sessionId: string, payload: RunSimulatorPayload): Promise<SimulatorRunResult> {
  return postJson<SimulatorRunResult>(`/api/v1/sessions/${sessionId}/simulator/runs`, payload);
}
