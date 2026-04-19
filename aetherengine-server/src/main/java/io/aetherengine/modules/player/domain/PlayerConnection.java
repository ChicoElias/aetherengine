package io.aetherengine.modules.player.domain;

import java.time.Instant;

public record PlayerConnection(
        String connectionId,
        String playerId,
        String sessionId,
        PlayerConnectionState state,
        Instant connectedAt,
        Instant lastSeenAt
) {
}

