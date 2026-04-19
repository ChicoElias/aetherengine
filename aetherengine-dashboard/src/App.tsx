import { useEffect, useState } from "react";
import type {
  CreateSessionPayload,
  DashboardSession,
  EventFeedItem,
  JoinedPlayerConnection,
  JoinSessionPayload,
  RunSimulatorPayload,
  SessionDetail,
  SessionTelemetry,
  SimulatorRunResult,
  TelemetryOverview
} from "./app/types";
import { AppShell } from "./components/layout/AppShell";
import {
  createSession,
  getRecentSessionEvents,
  getSession,
  getSessionTelemetry,
  getTelemetryOverview,
  joinSession,
  leaveSession,
  listActiveSessions,
  runSessionSimulator
} from "./features/sessions/api";
import { createRealtimeClient } from "./lib/ws";
import { SessionDetailPage } from "./pages/SessionDetailPage";
import { SessionsPage } from "./pages/SessionsPage";

export default function App() {
  const [sessions, setSessions] = useState<DashboardSession[]>([]);
  const [selectedSessionId, setSelectedSessionId] = useState<string | null>(null);
  const [selectedSession, setSelectedSession] = useState<SessionDetail | null>(null);
  const [telemetry, setTelemetry] = useState<SessionTelemetry | undefined>();
  const [overview, setOverview] = useState<TelemetryOverview | undefined>();
  const [sessionsLoading, setSessionsLoading] = useState(true);
  const [detailLoading, setDetailLoading] = useState(false);
  const [presenceActionLoading, setPresenceActionLoading] = useState(false);
  const [simulatorActionLoading, setSimulatorActionLoading] = useState(false);
  const [sessionsError, setSessionsError] = useState<string | null>(null);
  const [detailError, setDetailError] = useState<string | null>(null);
  const [events, setEvents] = useState<EventFeedItem[]>([]);
  const [joinedConnections, setJoinedConnections] = useState<Record<string, JoinedPlayerConnection>>({});
  const [simulatorRuns, setSimulatorRuns] = useState<Record<string, SimulatorRunResult>>({});

  useEffect(() => {
    void loadSessions();
  }, []);

  useEffect(() => {
    const realtimeClient = createRealtimeClient();
    let overviewSubscription: { unsubscribe: () => void } | null = null;
    let cancelled = false;

    void realtimeClient.connect()
      .then(() => {
        if (cancelled) {
          realtimeClient.disconnect();
          return;
        }

        overviewSubscription = realtimeClient.subscribe("/topic/telemetry/overview", (payload) => {
          const nextOverview = toTelemetryOverview(payload);
          if (!nextOverview) {
            return;
          }

          setOverview(nextOverview);
        });
      })
      .catch(() => undefined);

    return () => {
      cancelled = true;
      overviewSubscription?.unsubscribe();
      realtimeClient.disconnect();
    };
  }, []);

  useEffect(() => {
    if (!selectedSessionId) {
      setSelectedSession(null);
      setTelemetry(undefined);
      setEvents([]);
      setDetailError(null);
      return;
    }

    void loadSessionDetail(selectedSessionId);
  }, [selectedSessionId]);

  useEffect(() => {
    if (!selectedSessionId) {
      return;
    }

    const realtimeClient = createRealtimeClient();
    let eventSubscription: { unsubscribe: () => void } | null = null;
    let telemetrySubscription: { unsubscribe: () => void } | null = null;
    let cancelled = false;

    void realtimeClient.connect()
      .then(() => {
        if (cancelled) {
          realtimeClient.disconnect();
          return;
        }

        eventSubscription = realtimeClient.subscribe(`/topic/sessions/${selectedSessionId}/events`, (payload) => {
          const nextEvent = toEventFeedItem(payload);
          if (!nextEvent) {
            return;
          }

          setEvents((current) => [nextEvent, ...current.filter((event) => event.eventId !== nextEvent.eventId)]);
        });

        telemetrySubscription = realtimeClient.subscribe(`/topic/sessions/${selectedSessionId}/telemetry`, (payload) => {
          const nextTelemetry = toSessionTelemetry(payload);
          if (!nextTelemetry) {
            return;
          }

          setTelemetry(nextTelemetry);
          setSessions((current) => current.map((session) => (
            session.sessionId === nextTelemetry.sessionId
              ? { ...session, connectedPlayers: nextTelemetry.connectedPlayers }
              : session
          )));
          setSelectedSession((current) => {
            if (!current || current.sessionId !== nextTelemetry.sessionId) {
              return current;
            }

            return {
              ...current,
              connectedPlayers: nextTelemetry.connectedPlayers
            };
          });
        });
      })
      .catch(() => undefined);

    return () => {
      cancelled = true;
      eventSubscription?.unsubscribe();
      telemetrySubscription?.unsubscribe();
      realtimeClient.disconnect();
    };
  }, [selectedSessionId]);

  async function loadSessions(preferredSessionId?: string) {
    setSessionsLoading(true);
    setSessionsError(null);

    try {
      const [loadedSessions, loadedOverview] = await Promise.all([
        listActiveSessions(),
        getTelemetryOverview()
      ]);

      setSessions(loadedSessions);
      setOverview(loadedOverview);

      const nextSelectedSessionId = resolveSelectedSessionId(
        loadedSessions,
        preferredSessionId ?? selectedSessionId
      );
      setSelectedSessionId(nextSelectedSessionId);
    } catch (error) {
      setSessionsError(toMessage(error, "Unable to load sessions from the backend."));
      setSessions([]);
      setOverview(undefined);
      setSelectedSessionId(null);
    } finally {
      setSessionsLoading(false);
    }
  }

  async function loadSessionDetail(sessionId: string) {
    setDetailLoading(true);
    setDetailError(null);

    try {
      const [loadedSession, loadedTelemetry, loadedEvents] = await Promise.all([
        getSession(sessionId),
        getSessionTelemetry(sessionId),
        getRecentSessionEvents(sessionId)
      ]);

      setSelectedSession(loadedSession);
      setTelemetry(loadedTelemetry);
      setEvents(loadedEvents);
    } catch (error) {
      setDetailError(toMessage(error, "Unable to load session detail."));
      setSelectedSession(null);
      setTelemetry(undefined);
      setEvents([]);
    } finally {
      setDetailLoading(false);
    }
  }

  async function handleCreateSession(payload: CreateSessionPayload) {
    setSessionsError(null);

    try {
      const createdSession = await createSession(payload);
      await loadSessions(createdSession.sessionId);
    } catch (error) {
      setSessionsError(toMessage(error, "Unable to create session."));
    }
  }

  async function handleJoinSession(sessionId: string, payload: JoinSessionPayload) {
    setDetailError(null);
    setPresenceActionLoading(true);

    try {
      const joinedConnection = await joinSession(sessionId, payload);
      setJoinedConnections((current) => ({
        ...current,
        [sessionId]: joinedConnection
      }));
      await Promise.all([loadSessions(sessionId), loadSessionDetail(sessionId)]);
    } catch (error) {
      setDetailError(toMessage(error, "Unable to join session."));
    } finally {
      setPresenceActionLoading(false);
    }
  }

  async function handleLeaveSession(sessionId: string) {
    const joinedConnection = joinedConnections[sessionId];
    if (!joinedConnection) {
      return;
    }

    setDetailError(null);
    setPresenceActionLoading(true);

    try {
      await leaveSession(sessionId, {
        connectionId: joinedConnection.connectionId
      });
      setJoinedConnections((current) => {
        const next = { ...current };
        delete next[sessionId];
        return next;
      });
      await Promise.all([loadSessions(sessionId), loadSessionDetail(sessionId)]);
    } catch (error) {
      setDetailError(toMessage(error, "Unable to leave session."));
    } finally {
      setPresenceActionLoading(false);
    }
  }

  async function handleRunSimulator(sessionId: string, payload: RunSimulatorPayload) {
    setDetailError(null);
    setSimulatorActionLoading(true);

    try {
      const runResult = await runSessionSimulator(sessionId, payload);
      setSimulatorRuns((current) => ({
        ...current,
        [sessionId]: runResult
      }));
    } catch (error) {
      setDetailError(toMessage(error, "Unable to run the local simulator."));
    } finally {
      setSimulatorActionLoading(false);
    }
  }

  return (
    <AppShell>
      <SessionsPage
        sessions={sessions}
        overview={overview}
        selectedSessionId={selectedSessionId}
        isLoading={sessionsLoading}
        error={sessionsError}
        onSelect={(session) => setSelectedSessionId(session.sessionId)}
        onCreateSession={handleCreateSession}
      />
      <SessionDetailPage
        session={selectedSession}
        telemetry={telemetry}
        events={events}
        isLoading={detailLoading}
        isPresenceActionLoading={presenceActionLoading}
        isSimulatorActionLoading={simulatorActionLoading}
        joinedConnection={selectedSessionId ? joinedConnections[selectedSessionId] ?? null : null}
        simulatorResult={selectedSessionId ? simulatorRuns[selectedSessionId] ?? null : null}
        onJoinSession={handleJoinSession}
        onLeaveSession={handleLeaveSession}
        onRunSimulator={handleRunSimulator}
        error={detailError}
      />
    </AppShell>
  );
}

function resolveSelectedSessionId(
  sessions: DashboardSession[],
  currentSelection: string | null
): string | null {
  if (sessions.length === 0) {
    return null;
  }

  const selectionStillExists = currentSelection
    ? sessions.some((session) => session.sessionId === currentSelection)
    : false;

  return selectionStillExists ? currentSelection : sessions[0].sessionId;
}

function toMessage(error: unknown, fallback: string): string {
  return error instanceof Error ? error.message : fallback;
}

function toEventFeedItem(payload: unknown): EventFeedItem | null {
  if (!payload || typeof payload !== "object") {
    return null;
  }

  const event = payload as {
    eventId?: string;
    type?: string;
    playerId?: string | null;
    payloadSummary?: string;
    createdAt?: string;
  };

  if (!event.eventId || !event.type || !event.createdAt) {
    return null;
  }

  return {
    eventId: event.eventId,
    type: event.type,
    playerId: event.playerId ?? null,
    payloadSummary: event.payloadSummary ?? "{}",
    occurredAt: event.createdAt
  };
}

function toSessionTelemetry(payload: unknown): SessionTelemetry | null {
  if (!payload || typeof payload !== "object") {
    return null;
  }

  const telemetryPayload = payload as Partial<SessionTelemetry>;
  if (!telemetryPayload.sessionId || !telemetryPayload.capturedAt) {
    return null;
  }

  return {
    sessionId: telemetryPayload.sessionId,
    activeSessions: telemetryPayload.activeSessions ?? 0,
    connectedPlayers: telemetryPayload.connectedPlayers ?? 0,
    roomCapacity: telemetryPayload.roomCapacity ?? 0,
    availableSlots: telemetryPayload.availableSlots ?? 0,
    publishedEvents: telemetryPayload.publishedEvents ?? 0,
    failedEvents: telemetryPayload.failedEvents ?? 0,
    averageEventLatencyMs: telemetryPayload.averageEventLatencyMs ?? 0,
    p95EventLatencyMs: telemetryPayload.p95EventLatencyMs ?? 0,
    p99EventLatencyMs: telemetryPayload.p99EventLatencyMs ?? 0,
    capturedAt: telemetryPayload.capturedAt
  };
}

function toTelemetryOverview(payload: unknown): TelemetryOverview | null {
  if (!payload || typeof payload !== "object") {
    return null;
  }

  const overviewPayload = payload as Partial<TelemetryOverview>;
  if (overviewPayload.activeSessions == null || overviewPayload.activeRooms == null) {
    return null;
  }

  return {
    activeSessions: overviewPayload.activeSessions,
    activeRooms: overviewPayload.activeRooms,
    connectedPlayers: overviewPayload.connectedPlayers ?? 0,
    totalCapacity: overviewPayload.totalCapacity ?? 0,
    publishedEvents: overviewPayload.publishedEvents ?? 0,
    failedEvents: overviewPayload.failedEvents ?? 0,
    averageEventLatencyMs: overviewPayload.averageEventLatencyMs ?? 0,
    p95EventLatencyMs: overviewPayload.p95EventLatencyMs ?? 0,
    p99EventLatencyMs: overviewPayload.p99EventLatencyMs ?? 0
  };
}
