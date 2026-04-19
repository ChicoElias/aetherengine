package io.aetherengine.modules.telemetry.application;

import io.aetherengine.modules.player.application.PlayerPresenceTracker;
import io.aetherengine.modules.session.domain.SessionLifecycle;
import io.aetherengine.modules.session.infrastructure.SessionEntity;
import io.aetherengine.modules.session.infrastructure.SessionRepository;
import io.aetherengine.modules.telemetry.domain.EventTelemetrySnapshot;
import io.aetherengine.modules.telemetry.domain.SessionTelemetrySnapshot;
import io.aetherengine.modules.telemetry.api.SessionTelemetryResponse;
import io.aetherengine.modules.telemetry.api.TelemetryOverviewResponse;
import io.aetherengine.modules.telemetry.infrastructure.RealtimeMetrics;
import io.aetherengine.shared.time.TimeProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class SessionTelemetryService implements TelemetrySnapshotView {

    private final SessionRepository sessionRepository;
    private final PlayerPresenceTracker playerPresenceTracker;
    private final RealtimeMetrics realtimeMetrics;
    private final TimeProvider timeProvider;

    public SessionTelemetryService(SessionRepository sessionRepository,
                                   PlayerPresenceTracker playerPresenceTracker,
                                   RealtimeMetrics realtimeMetrics,
                                   TimeProvider timeProvider) {
        this.sessionRepository = sessionRepository;
        this.playerPresenceTracker = playerPresenceTracker;
        this.realtimeMetrics = realtimeMetrics;
        this.timeProvider = timeProvider;
    }

    @Override
    public Optional<SessionTelemetryResponse> currentSnapshot(String sessionId) {
        return sessionRepository.findById(sessionId)
                .map(this::toSnapshot)
                .map(this::toResponse);
    }

    @Override
    public TelemetryOverviewResponse overview() {
        long activeSessions = sessionRepository.countByLifecycle(SessionLifecycle.ACTIVE);
        long totalCapacity = sessionRepository.findByLifecycleOrderByCreatedAtDesc(SessionLifecycle.ACTIVE)
                .stream()
                .mapToInt(session -> session.getRoom().getMaxPlayers())
                .sum();
        EventTelemetrySnapshot eventTelemetry = realtimeMetrics.overallSnapshot();

        return new TelemetryOverviewResponse(
                activeSessions,
                activeSessions,
                playerPresenceTracker.totalConnectedPlayers(),
                totalCapacity,
                eventTelemetry.publishedEvents(),
                eventTelemetry.failedEvents(),
                eventTelemetry.averageLatencyMs(),
                eventTelemetry.p95LatencyMs(),
                eventTelemetry.p99LatencyMs()
        );
    }

    private SessionTelemetrySnapshot toSnapshot(SessionEntity session) {
        int connectedPlayers = playerPresenceTracker.connectedPlayersForSession(session.getSessionId());
        int roomCapacity = session.getRoom().getMaxPlayers();
        EventTelemetrySnapshot eventTelemetry = realtimeMetrics.sessionSnapshot(session.getSessionId());

        return new SessionTelemetrySnapshot(
                session.getSessionId(),
                sessionRepository.countByLifecycle(SessionLifecycle.ACTIVE),
                connectedPlayers,
                roomCapacity,
                Math.max(roomCapacity - connectedPlayers, 0),
                eventTelemetry.publishedEvents(),
                eventTelemetry.failedEvents(),
                eventTelemetry.averageLatencyMs(),
                eventTelemetry.p95LatencyMs(),
                eventTelemetry.p99LatencyMs(),
                timeProvider.now()
        );
    }

    private SessionTelemetryResponse toResponse(SessionTelemetrySnapshot snapshot) {
        return new SessionTelemetryResponse(
                snapshot.sessionId(),
                snapshot.activeSessions(),
                snapshot.connectedPlayers(),
                snapshot.roomCapacity(),
                snapshot.availableSlots(),
                snapshot.publishedEvents(),
                snapshot.failedEvents(),
                snapshot.averageEventLatencyMs(),
                snapshot.p95EventLatencyMs(),
                snapshot.p99EventLatencyMs(),
                snapshot.capturedAt()
        );
    }
}
