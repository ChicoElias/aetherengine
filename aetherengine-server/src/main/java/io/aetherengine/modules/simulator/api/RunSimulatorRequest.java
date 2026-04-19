package io.aetherengine.modules.simulator.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record RunSimulatorRequest(
        @Min(value = 1, message = "simulatedPlayers must be at least 1")
        @Max(value = 64, message = "simulatedPlayers must not exceed 64")
        int simulatedPlayers,

        @Min(value = 1, message = "totalEvents must be at least 1")
        @Max(value = 10_000, message = "totalEvents must not exceed 10000")
        int totalEvents,

        @Min(value = 1, message = "burstSize must be at least 1")
        @Max(value = 1_000, message = "burstSize must not exceed 1000")
        Integer burstSize,

        @Min(value = 0, message = "burstIntervalMs must be 0 or greater")
        @Max(value = 5_000, message = "burstIntervalMs must not exceed 5000")
        Long burstIntervalMs,

        @Size(max = 80, message = "eventType must not exceed 80 characters")
        String eventType
) {
}
