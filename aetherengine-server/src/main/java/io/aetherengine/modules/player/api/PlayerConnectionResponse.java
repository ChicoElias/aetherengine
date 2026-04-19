package io.aetherengine.modules.player.api;

import io.aetherengine.modules.player.domain.PlayerConnectionState;

import java.time.Instant;

public record PlayerConnectionResponse(
        String connectionId,
        String playerId,
        String displayName,
        String sessionId,
        PlayerConnectionState state,
        Instant connectedAt,
        Instant lastSeenAt
) {
}
