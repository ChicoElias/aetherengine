package io.aetherengine.modules.player.domain;

import java.time.Instant;

public record Player(
        String playerId,
        String displayName,
        String sessionId,
        Instant joinedAt
) {
}

