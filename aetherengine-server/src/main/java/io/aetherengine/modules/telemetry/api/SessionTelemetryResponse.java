package io.aetherengine.modules.telemetry.api;

import java.time.Instant;

public record SessionTelemetryResponse(
        String sessionId,
        long activeSessions,
        int connectedPlayers,
        int roomCapacity,
        int availableSlots,
        long publishedEvents,
        long failedEvents,
        double averageEventLatencyMs,
        double p95EventLatencyMs,
        double p99EventLatencyMs,
        Instant capturedAt
) {
}
