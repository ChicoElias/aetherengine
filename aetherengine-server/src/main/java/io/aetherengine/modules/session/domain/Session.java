package io.aetherengine.modules.session.domain;

import java.time.Instant;

public record Session(
        String sessionId,
        String roomId,
        SessionLifecycle lifecycle,
        int connectedPlayers,
        Instant createdAt,
        Instant startedAt,
        Instant endedAt
) {
}

