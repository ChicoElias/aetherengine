package io.aetherengine.modules.gameevent.domain;

import java.time.Instant;
import java.util.Map;

public record GameEvent(
        String eventId,
        String roomId,
        String sessionId,
        String playerId,
        String type,
        Map<String, Object> payload,
        Instant createdAt
) {
}

