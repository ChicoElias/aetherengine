package io.aetherengine.modules.gameevent.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "session_events")
public class GameEventEntity {

    @Id
    @Column(name = "event_id", length = 64, nullable = false, updatable = false)
    private String eventId;

    @Column(name = "room_id", length = 64, nullable = false)
    private String roomId;

    @Column(name = "session_id", length = 64, nullable = false)
    private String sessionId;

    @Column(name = "player_id", length = 64)
    private String playerId;

    @Column(name = "event_type", length = 80, nullable = false)
    private String type;

    @Lob
    @Column(name = "payload_json", nullable = false)
    private String payloadJson;

    @Column(name = "payload_summary", length = 220, nullable = false)
    private String payloadSummary;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected GameEventEntity() {
    }

    public static GameEventEntity create(String eventId,
                                         String roomId,
                                         String sessionId,
                                         String playerId,
                                         String type,
                                         String payloadJson,
                                         String payloadSummary,
                                         Instant createdAt) {
        GameEventEntity entity = new GameEventEntity();
        entity.eventId = eventId;
        entity.roomId = roomId;
        entity.sessionId = sessionId;
        entity.playerId = playerId;
        entity.type = type;
        entity.payloadJson = payloadJson;
        entity.payloadSummary = payloadSummary;
        entity.createdAt = createdAt;
        return entity;
    }

    public String getEventId() {
        return eventId;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getType() {
        return type;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public String getPayloadSummary() {
        return payloadSummary;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

