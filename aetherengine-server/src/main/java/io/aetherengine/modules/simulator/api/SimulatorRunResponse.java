package io.aetherengine.modules.simulator.api;

import java.time.Instant;

public record SimulatorRunResponse(
        String runId,
        String sessionId,
        int simulatedPlayers,
        int requestedEvents,
        int burstSize,
        long burstIntervalMs,
        String eventType,
        long publishedEvents,
        long failedEvents,
        Instant startedAt,
        Instant completedAt,
        long durationMs
) {
}
