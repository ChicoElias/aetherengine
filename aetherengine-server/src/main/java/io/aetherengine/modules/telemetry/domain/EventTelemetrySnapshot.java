package io.aetherengine.modules.telemetry.domain;

public record EventTelemetrySnapshot(
        long publishedEvents,
        long failedEvents,
        double averageLatencyMs,
        double p95LatencyMs,
        double p99LatencyMs
) {
}
