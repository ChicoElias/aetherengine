package io.aetherengine.modules.session.api;

import io.aetherengine.modules.session.domain.SessionLifecycle;

import java.time.Instant;

public record SessionDetailResponse(
        String sessionId,
        String roomId,
        String roomName,
        int maxPlayers,
        SessionLifecycle lifecycle,
        int connectedPlayers,
        Instant createdAt,
        Instant startedAt,
        Instant endedAt
) {
}
