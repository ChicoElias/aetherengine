package io.aetherengine.modules.session.infrastructure;

import io.aetherengine.modules.session.domain.SessionLifecycle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "sessions")
public class SessionEntity {

    @Id
    @Column(name = "session_id", length = 64, nullable = false, updatable = false)
    private String sessionId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private RoomEntity room;

    @Enumerated(EnumType.STRING)
    @Column(name = "lifecycle", length = 32, nullable = false)
    private SessionLifecycle lifecycle;

    @Column(name = "connected_players", nullable = false)
    private int connectedPlayers;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    protected SessionEntity() {
    }

    public static SessionEntity create(String sessionId, RoomEntity room, SessionLifecycle lifecycle, Instant createdAt) {
        SessionEntity entity = new SessionEntity();
        entity.sessionId = sessionId;
        entity.room = room;
        entity.lifecycle = lifecycle;
        entity.connectedPlayers = 0;
        entity.createdAt = createdAt;
        entity.startedAt = createdAt;
        return entity;
    }

    public String getSessionId() {
        return sessionId;
    }

    public RoomEntity getRoom() {
        return room;
    }

    public SessionLifecycle getLifecycle() {
        return lifecycle;
    }

    public int getConnectedPlayers() {
        return connectedPlayers;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }
}

