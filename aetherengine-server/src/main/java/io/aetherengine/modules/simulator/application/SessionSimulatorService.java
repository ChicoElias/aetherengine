package io.aetherengine.modules.simulator.application;

import io.aetherengine.modules.gameevent.api.PublishGameEventRequest;
import io.aetherengine.modules.gameevent.application.GameEventUseCases;
import io.aetherengine.modules.player.api.PlayerConnectionResponse;
import io.aetherengine.modules.player.application.PlayerPresenceTracker;
import io.aetherengine.modules.session.api.JoinSessionRequest;
import io.aetherengine.modules.session.api.LeaveSessionRequest;
import io.aetherengine.modules.session.application.SessionUseCases;
import io.aetherengine.modules.session.domain.SessionLifecycle;
import io.aetherengine.modules.session.infrastructure.SessionEntity;
import io.aetherengine.modules.session.infrastructure.SessionRepository;
import io.aetherengine.modules.telemetry.application.OverviewTelemetryPush;
import io.aetherengine.modules.simulator.api.RunSimulatorRequest;
import io.aetherengine.modules.simulator.api.SimulatorRunResponse;
import io.aetherengine.modules.telemetry.application.SessionTelemetryPush;
import io.aetherengine.shared.ids.IdGenerator;
import io.aetherengine.shared.time.TimeProvider;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

@Service
public class SessionSimulatorService implements SessionSimulatorUseCases {

    private static final String DEFAULT_EVENT_TYPE = "simulator.pulse";

    private final SessionRepository sessionRepository;
    private final SessionUseCases sessionUseCases;
    private final PlayerPresenceTracker playerPresenceTracker;
    private final GameEventUseCases gameEventUseCases;
    private final SessionTelemetryPush sessionTelemetryPush;
    private final OverviewTelemetryPush overviewTelemetryPush;
    private final IdGenerator idGenerator;
    private final TimeProvider timeProvider;

    public SessionSimulatorService(SessionRepository sessionRepository,
                                   SessionUseCases sessionUseCases,
                                   PlayerPresenceTracker playerPresenceTracker,
                                   GameEventUseCases gameEventUseCases,
                                   SessionTelemetryPush sessionTelemetryPush,
                                   OverviewTelemetryPush overviewTelemetryPush,
                                   IdGenerator idGenerator,
                                   TimeProvider timeProvider) {
        this.sessionRepository = sessionRepository;
        this.sessionUseCases = sessionUseCases;
        this.playerPresenceTracker = playerPresenceTracker;
        this.gameEventUseCases = gameEventUseCases;
        this.sessionTelemetryPush = sessionTelemetryPush;
        this.overviewTelemetryPush = overviewTelemetryPush;
        this.idGenerator = idGenerator;
        this.timeProvider = timeProvider;
    }

    @Override
    public SimulatorRunResponse run(String sessionId, RunSimulatorRequest request) {
        SessionEntity session = findSession(sessionId);
        validateSimulationTarget(session, request);

        String runId = idGenerator.nextId();
        String eventType = resolveEventType(request);
        int burstSize = Math.min(resolveBurstSize(request), request.totalEvents());
        long burstIntervalMs = request.burstIntervalMs() == null ? 0L : request.burstIntervalMs();
        Instant startedAt = timeProvider.now();

        List<PlayerConnectionResponse> simulatedConnections = joinSimulatedPlayers(sessionId, request.simulatedPlayers());

        SimulationOutcome outcome;
        try {
            outcome = publishSimulatedEvents(
                    runId,
                    sessionId,
                    eventType,
                    request.totalEvents(),
                    burstSize,
                    burstIntervalMs,
                    simulatedConnections
            );
        } finally {
            leaveSimulatedPlayers(sessionId, simulatedConnections);
        }

        Instant completedAt = timeProvider.now();
        sessionTelemetryPush.publishSessionSnapshotNow(sessionId);
        overviewTelemetryPush.publishOverviewNow();
        return new SimulatorRunResponse(
                runId,
                sessionId,
                simulatedConnections.size(),
                request.totalEvents(),
                burstSize,
                burstIntervalMs,
                eventType,
                outcome.publishedEvents(),
                outcome.failedEvents(),
                startedAt,
                completedAt,
                Duration.between(startedAt, completedAt).toMillis()
        );
    }

    private SessionEntity findSession(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Session not found: " + sessionId));
    }

    private void validateSimulationTarget(SessionEntity session, RunSimulatorRequest request) {
        if (session.getLifecycle() != SessionLifecycle.ACTIVE) {
            throw new IllegalArgumentException("Only active sessions can run the local simulator");
        }

        int availableSlots = session.getRoom().getMaxPlayers()
                - playerPresenceTracker.connectedPlayersForSession(session.getSessionId());
        if (request.simulatedPlayers() > availableSlots) {
            throw new IllegalArgumentException("Simulator exceeds available session slots");
        }
    }

    private List<PlayerConnectionResponse> joinSimulatedPlayers(String sessionId, int simulatedPlayers) {
        List<PlayerConnectionResponse> joinedConnections = new ArrayList<>(simulatedPlayers);
        try {
            for (int index = 0; index < simulatedPlayers; index++) {
                joinedConnections.add(sessionUseCases.joinSession(
                        sessionId,
                        new JoinSessionRequest("SimClient-" + (index + 1))
                ));
            }
            return joinedConnections;
        } catch (RuntimeException exception) {
            leaveSimulatedPlayers(sessionId, joinedConnections);
            throw exception;
        }
    }

    private void leaveSimulatedPlayers(String sessionId, List<PlayerConnectionResponse> joinedConnections) {
        for (PlayerConnectionResponse connection : joinedConnections) {
            try {
                sessionUseCases.leaveSession(sessionId, new LeaveSessionRequest(connection.connectionId()));
            } catch (NoSuchElementException ignored) {
                // A best-effort cleanup is sufficient for the local simulator.
            }
        }
    }

    private SimulationOutcome publishSimulatedEvents(String runId,
                                                     String sessionId,
                                                     String eventType,
                                                     int totalEvents,
                                                     int burstSize,
                                                     long burstIntervalMs,
                                                     List<PlayerConnectionResponse> simulatedConnections) {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<SimulationOutcome>> futures = IntStream.range(0, simulatedConnections.size())
                    .mapToObj(index -> executor.submit(() -> publishForClient(
                            runId,
                            sessionId,
                            eventType,
                            burstSize,
                            burstIntervalMs,
                            simulatedConnections.get(index),
                            index,
                            eventsForClient(totalEvents, simulatedConnections.size(), index)
                    )))
                    .toList();

            long publishedEvents = 0;
            long failedEvents = 0;
            for (Future<SimulationOutcome> future : futures) {
                SimulationOutcome outcome = awaitOutcome(future);
                publishedEvents += outcome.publishedEvents();
                failedEvents += outcome.failedEvents();
            }

            return new SimulationOutcome(publishedEvents, failedEvents);
        }
    }

    private SimulationOutcome publishForClient(String runId,
                                               String sessionId,
                                               String eventType,
                                               int burstSize,
                                               long burstIntervalMs,
                                               PlayerConnectionResponse connection,
                                               int clientIndex,
                                               int eventsForClient) throws InterruptedException {
        long publishedEvents = 0;
        long failedEvents = 0;
        int publishedByClient = 0;
        int burstNumber = 0;

        while (publishedByClient < eventsForClient) {
            burstNumber++;
            int eventsInBurst = Math.min(burstSize, eventsForClient - publishedByClient);
            for (int sequenceInBurst = 0; sequenceInBurst < eventsInBurst; sequenceInBurst++) {
                int eventSequence = publishedByClient + 1;
                try {
                    gameEventUseCases.publishEvent(sessionId, new PublishGameEventRequest(
                            connection.playerId(),
                            eventType,
                            Map.of(
                                    "simulated", true,
                                    "simulatorRunId", runId,
                                    "clientIndex", clientIndex + 1,
                                    "displayName", connection.displayName(),
                                    "sequence", eventSequence,
                                    "burstNumber", burstNumber
                            )
                    ));
                    publishedEvents++;
                } catch (RuntimeException exception) {
                    failedEvents++;
                }
                publishedByClient++;
            }

            if (burstIntervalMs > 0 && publishedByClient < eventsForClient) {
                Thread.sleep(burstIntervalMs);
            }
        }

        return new SimulationOutcome(publishedEvents, failedEvents);
    }

    private SimulationOutcome awaitOutcome(Future<SimulationOutcome> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Simulator run was interrupted", exception);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Simulator run failed", cause);
        }
    }

    private int eventsForClient(int totalEvents, int simulatedPlayers, int clientIndex) {
        int baseEvents = totalEvents / simulatedPlayers;
        int remainder = totalEvents % simulatedPlayers;
        return baseEvents + (clientIndex < remainder ? 1 : 0);
    }

    private int resolveBurstSize(RunSimulatorRequest request) {
        return request.burstSize() == null ? Math.min(request.totalEvents(), 25) : request.burstSize();
    }

    private String resolveEventType(RunSimulatorRequest request) {
        if (request.eventType() == null || request.eventType().isBlank()) {
            return DEFAULT_EVENT_TYPE;
        }

        return request.eventType().trim();
    }

    private record SimulationOutcome(long publishedEvents, long failedEvents) {
    }
}
