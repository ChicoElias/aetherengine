package io.aetherengine.modules.telemetry.api;

public record TelemetryOverviewResponse(
        long activeSessions,
        long activeRooms,
        long connectedPlayers,
        long totalCapacity,
        long publishedEvents,
        long failedEvents,
        double averageEventLatencyMs,
        double p95EventLatencyMs,
        double p99EventLatencyMs
) {
}
