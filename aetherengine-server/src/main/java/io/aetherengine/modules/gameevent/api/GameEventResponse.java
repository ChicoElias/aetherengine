package io.aetherengine.modules.gameevent.api;

import java.time.Instant;

public record GameEventResponse(
        String eventId,
        String roomId,
        String sessionId,
        String playerId,
        String type,
        String payloadSummary,
        Instant createdAt
) {
}

