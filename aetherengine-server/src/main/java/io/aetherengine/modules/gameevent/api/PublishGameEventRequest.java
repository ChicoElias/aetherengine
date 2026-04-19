package io.aetherengine.modules.gameevent.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record PublishGameEventRequest(
        @Size(max = 64, message = "playerId must not exceed 64 characters")
        String playerId,

        @NotBlank(message = "type is required")
        @Size(max = 80, message = "type must not exceed 80 characters")
        String type,

        Map<String, Object> payload
) {
}

