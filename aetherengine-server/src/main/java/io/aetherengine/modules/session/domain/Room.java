package io.aetherengine.modules.session.domain;

import java.time.Instant;

public record Room(
        String roomId,
        String name,
        int maxPlayers,
        Instant createdAt
) {
}

