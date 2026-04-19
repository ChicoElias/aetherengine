package io.aetherengine.modules.session.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "rooms")
public class RoomEntity {

    @Id
    @Column(name = "room_id", length = 64, nullable = false, updatable = false)
    private String roomId;

    @Column(name = "name", length = 120, nullable = false)
    private String name;

    @Column(name = "max_players", nullable = false)
    private int maxPlayers;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected RoomEntity() {
    }

    public static RoomEntity create(String roomId, String name, int maxPlayers, Instant createdAt) {
        RoomEntity entity = new RoomEntity();
        entity.roomId = roomId;
        entity.name = name;
        entity.maxPlayers = maxPlayers;
        entity.createdAt = createdAt;
        return entity;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getName() {
        return name;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
