package io.aetherengine.modules.gameevent.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.aetherengine.modules.gameevent.api.GameEventResponse;
import io.aetherengine.modules.gameevent.api.PublishGameEventRequest;
import io.aetherengine.modules.gameevent.domain.GameEvent;
import io.aetherengine.modules.gameevent.infrastructure.GameEventEntity;
import io.aetherengine.modules.gameevent.infrastructure.GameEventRepository;
import io.aetherengine.modules.gameevent.infrastructure.SessionTopicNames;
import io.aetherengine.modules.session.domain.SessionLifecycle;
import io.aetherengine.modules.session.infrastructure.SessionEntity;
import io.aetherengine.modules.session.infrastructure.SessionRepository;
import io.aetherengine.modules.telemetry.application.OverviewTelemetryPush;
import io.aetherengine.modules.telemetry.application.SessionTelemetryPush;
import io.aetherengine.modules.telemetry.infrastructure.RealtimeMetrics;
import io.aetherengine.shared.ids.IdGenerator;
import io.aetherengine.shared.time.TimeProvider;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@Transactional
public class GameEventService implements GameEventUseCases, GameEventPublisher {

    private static final int MAX_LIMIT = 100;
    private static final int MAX_PAYLOAD_SUMMARY_LENGTH = 220;

    private final SessionRepository sessionRepository;
    private final GameEventRepository gameEventRepository;
    private final IdGenerator idGenerator;
    private final TimeProvider timeProvider;
    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final RealtimeMetrics realtimeMetrics;
    private final SessionTelemetryPush sessionTelemetryPush;
    private final OverviewTelemetryPush overviewTelemetryPush;

    public GameEventService(SessionRepository sessionRepository,
                            GameEventRepository gameEventRepository,
                            IdGenerator idGenerator,
                            TimeProvider timeProvider,
                            ObjectMapper objectMapper,
                            SimpMessagingTemplate messagingTemplate,
                            RealtimeMetrics realtimeMetrics,
                            SessionTelemetryPush sessionTelemetryPush,
                            OverviewTelemetryPush overviewTelemetryPush) {
        this.sessionRepository = sessionRepository;
        this.gameEventRepository = gameEventRepository;
        this.idGenerator = idGenerator;
        this.timeProvider = timeProvider;
        this.objectMapper = objectMapper;
        this.messagingTemplate = messagingTemplate;
        this.realtimeMetrics = realtimeMetrics;
        this.sessionTelemetryPush = sessionTelemetryPush;
        this.overviewTelemetryPush = overviewTelemetryPush;
    }

    @Override
    public GameEventResponse publishEvent(String sessionId, PublishGameEventRequest request) {
        SessionEntity session = findSession(sessionId);
        validateSessionAcceptsEvents(session);

        Map<String, Object> payload = request.payload() == null ? Map.of() : request.payload();
        String playerId = request.playerId() == null || request.playerId().isBlank() ? null : request.playerId().trim();
        String type = request.type().trim();

        GameEvent gameEvent = new GameEvent(
                idGenerator.nextId(),
                session.getRoom().getRoomId(),
                sessionId,
                playerId,
                type,
                payload,
                timeProvider.now()
        );

        long startedAtNanos = System.nanoTime();
        try {
            GameEventResponse response = publish(gameEvent);
            realtimeMetrics.recordPublishedEvent(sessionId);
            realtimeMetrics.recordEventLatency(sessionId, nanosToMillis(System.nanoTime() - startedAtNanos));
            sessionTelemetryPush.publishSessionSnapshot(sessionId);
            overviewTelemetryPush.publishOverview();
            return response;
        } catch (RuntimeException exception) {
            realtimeMetrics.recordFailedEvent(sessionId);
            sessionTelemetryPush.publishSessionSnapshot(sessionId);
            overviewTelemetryPush.publishOverview();
            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<GameEventResponse> recentEvents(String sessionId, int limit) {
        findSession(sessionId);
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);

        return gameEventRepository.findBySessionIdOrderByCreatedAtDesc(sessionId)
                .stream()
                .limit(safeLimit)
                .map(this::toResponse)
                .toList();
    }

    @Override
    public GameEventResponse publish(GameEvent gameEvent) {
        String payloadJson = toPayloadJson(gameEvent.payload());
        String payloadSummary = summarizePayload(payloadJson);

        GameEventEntity savedEvent = gameEventRepository.save(GameEventEntity.create(
                gameEvent.eventId(),
                gameEvent.roomId(),
                gameEvent.sessionId(),
                gameEvent.playerId(),
                gameEvent.type(),
                payloadJson,
                payloadSummary,
                gameEvent.createdAt()
        ));

        GameEventResponse response = toResponse(savedEvent);
        messagingTemplate.convertAndSend(SessionTopicNames.eventsTopic(gameEvent.sessionId()), response);
        return response;
    }

    private SessionEntity findSession(String sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Session not found: " + sessionId));
    }

    private void validateSessionAcceptsEvents(SessionEntity session) {
        if (session.getLifecycle() != SessionLifecycle.ACTIVE) {
            throw new IllegalArgumentException("Only active sessions can receive events");
        }
    }

    private String toPayloadJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to serialize event payload", exception);
        }
    }

    private String summarizePayload(String payloadJson) {
        if (payloadJson.length() <= MAX_PAYLOAD_SUMMARY_LENGTH) {
            return payloadJson;
        }

        return payloadJson.substring(0, MAX_PAYLOAD_SUMMARY_LENGTH - 3) + "...";
    }

    private GameEventResponse toResponse(GameEventEntity event) {
        return new GameEventResponse(
                event.getEventId(),
                event.getRoomId(),
                event.getSessionId(),
                event.getPlayerId(),
                event.getType(),
                event.getPayloadSummary(),
                event.getCreatedAt()
        );
    }

    private double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0;
    }
}
