package io.aetherengine.modules.session.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateSessionRequest(
        @NotBlank(message = "roomName is required")
        String roomName,

        @Min(value = 1, message = "maxPlayers must be at least 1")
        @Max(value = 128, message = "maxPlayers must not exceed 128")
        int maxPlayers
) {
}

