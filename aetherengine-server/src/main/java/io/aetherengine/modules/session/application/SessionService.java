package io.aetherengine.modules.session.application;

import io.aetherengine.modules.player.api.PlayerConnectionResponse;
import io.aetherengine.modules.player.domain.ActivePlayerPresence;
import io.aetherengine.modules.player.application.PlayerPresenceTracker;
import io.aetherengine.modules.session.api.CreateSessionRequest;
import io.aetherengine.modules.session.api.JoinSessionRequest;
import io.aetherengine.modules.session.api.LeaveSessionRequest;
import io.aetherengine.modules.session.api.SessionDetailResponse;
import io.aetherengine.modules.session.api.SessionSummaryResponse;
import io.aetherengine.modules.session.domain.SessionLifecycle;
import io.aetherengine.modules.session.infrastructure.RoomEntity;
import io.aetherengine.modules.session.infrastructure.RoomRepository;
import io.aetherengine.modules.session.infrastructure.SessionEntity;
import io.aetherengine.modules.session.infrastructure.SessionRepository;
import io.aetherengine.modules.telemetry.application.OverviewTelemetryPush;
import io.aetherengine.modules.telemetry.application.SessionTelemetryPush;
import io.aetherengine.modules.telemetry.api.SessionTelemetryResponse;
import io.aetherengine.modules.telemetry.application.TelemetrySnapshotView;
import io.aetherengine.modules.telemetry.infrastructure.RealtimeMetrics;
import io.aetherengine.shared.ids.IdGenerator;
import io.aetherengine.shared.time.TimeProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class SessionService implements SessionUseCases {

    private final RoomRepository roomRepository;
    private final SessionRepository sessionRepository;
    private final IdGenerator idGenerator;
    private final TimeProvider timeProvider;
    private final TelemetrySnapshotView telemetrySnapshotView;
    private final SessionTelemetryPush sessionTelemetryPush;
    private final OverviewTelemetryPush overviewTelemetryPush;
    private final PlayerPresenceTracker playerPresenceTracker;
    private final RealtimeMetrics realtimeMetrics;

    public SessionService(RoomRepository roomRepository,
                          SessionRepository sessionRepository,
                          IdGenerator idGenerator,
                          TimeProvider timeProvider,
                          TelemetrySnapshotView telemetrySnapshotView,
                          SessionTelemetryPush sessionTelemetryPush,
                          OverviewTelemetryPush overviewTelemetryPush,
                          PlayerPresenceTracker playerPresenceTracker,
                          RealtimeMetrics realtimeMetrics) {
        this.roomRepository = roomRepository;
        this.sessionRepository = sessionRepository;
        this.idGenerator = idGenerator;
        this.timeProvider = timeProvider;
        this.telemetrySnapshotView = telemetrySnapshotView;
        this.sessionTelemetryPush = sessionTelemetryPush;
        this.overviewTelemetryPush = overviewTelemetryPush;
        this.playerPresenceTracker = playerPresenceTracker;
        this.realtimeMetrics = realtimeMetrics;
    }

    @Override
    public SessionDetailResponse createSession(CreateSessionRequest request) {
        Instant now = timeProvider.now();

        RoomEntity room = roomRepository.save(RoomEntity.create(
                idGenerator.nextId(),
                request.roomName().trim(),
                request.maxPlayers(),
                now
        ));

        SessionEntity session = sessionRepository.save(SessionEntity.create(
                idGenerator.nextId(),
                room,
                SessionLifecycle.ACTIVE,
                now
        ));

        syncRealtimeMetrics();
        sessionTelemetryPush.publishSessionSnapshotNow(session.getSessionId());
        overviewTelemetryPush.publishOverviewNow();
        return toDetailResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionSummaryResponse> listActiveSessions() {
        return sessionRepository.findByLifecycleOrderByCreatedAtDesc(SessionLifecycle.ACTIVE)
                .stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SessionDetailResponse getSession(String sessionId) {
        return toDetailResponse(findSession(sessionId));
    }

    @Override
    public PlayerConnectionResponse joinSession(String sessionId, JoinSessionRequest request) {
        SessionEntity session = findSession(sessionId);
        validateSessionIsJoinable(session);
        String displayName = request.displayName().trim();
        if (displayName.isBlank()) {
            throw new IllegalArgumentException("displayName is required");
        }

        ActivePlayerPresence presence = playerPresenceTracker.joinSession(
                sessionId,
                displayName,
                session.getRoom().getMaxPlayers()
        );

        syncRealtimeMetrics();
        sessionTelemetryPush.publishSessionSnapshot(sessionId);
        overviewTelemetryPush.publishOverview();
        return toPlayerConnectionResponse(presence);
    }

    @Override
    public void leaveSession(String sessionId, LeaveSessionRequest request) {
        findSession(sessionId);
        playerPresenceTracker.leaveSession(sessionId, request.connectionId());
        syncRealtimeMetrics();
        sessionTelemetryPush.publishSessionSnapshot(sessionId);
        overviewTelemetryPush.publishOverview();
    }

    @Override
    @Transactional(readOnly = true)
    public SessionTelemetryResponse getSessionTelemetry(String sessionId) {
        findSession(sessionId);
        SessionTelemetryResponse response = telemetrySnapshotView.currentSnapshot(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Session not found: " + sessionId));

        syncRealtimeMetrics();
        return response;
    }

    private SessionEntity findSession(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Session not found: " + sessionId));
    }

    private SessionSummaryResponse toSummaryResponse(SessionEntity session) {
        int connectedPlayers = playerPresenceTracker.connectedPlayersForSession(session.getSessionId());

        return new SessionSummaryResponse(
                session.getSessionId(),
                session.getRoom().getRoomId(),
                session.getRoom().getName(),
                session.getRoom().getMaxPlayers(),
                session.getLifecycle(),
                connectedPlayers,
                session.getCreatedAt()
        );
    }

    private SessionDetailResponse toDetailResponse(SessionEntity session) {
        int connectedPlayers = playerPresenceTracker.connectedPlayersForSession(session.getSessionId());

        return new SessionDetailResponse(
                session.getSessionId(),
                session.getRoom().getRoomId(),
                session.getRoom().getName(),
                session.getRoom().getMaxPlayers(),
                session.getLifecycle(),
                connectedPlayers,
                session.getCreatedAt(),
                session.getStartedAt(),
                session.getEndedAt()
        );
    }

    private PlayerConnectionResponse toPlayerConnectionResponse(ActivePlayerPresence presence) {
        return new PlayerConnectionResponse(
                presence.connection().connectionId(),
                presence.player().playerId(),
                presence.player().displayName(),
                presence.connection().sessionId(),
                presence.connection().state(),
                presence.connection().connectedAt(),
                presence.connection().lastSeenAt()
        );
    }

    private void validateSessionIsJoinable(SessionEntity session) {
        if (session.getLifecycle() != SessionLifecycle.ACTIVE) {
            throw new IllegalArgumentException("Only active sessions can accept players");
        }
    }

    private void syncRealtimeMetrics() {
        realtimeMetrics.setActiveSessions((int) sessionRepository.countByLifecycle(SessionLifecycle.ACTIVE));
        realtimeMetrics.setConnectedPlayers(playerPresenceTracker.totalConnectedPlayers());
    }
}
