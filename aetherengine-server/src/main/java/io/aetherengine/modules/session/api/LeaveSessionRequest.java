package io.aetherengine.modules.session.api;

import jakarta.validation.constraints.NotBlank;

public record LeaveSessionRequest(
        @NotBlank(message = "connectionId is required")
        String connectionId
) {
}

