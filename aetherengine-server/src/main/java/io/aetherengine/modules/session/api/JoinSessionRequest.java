package io.aetherengine.modules.session.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinSessionRequest(
        @NotBlank(message = "displayName is required")
        @Size(max = 40, message = "displayName must not exceed 40 characters")
        String displayName
) {
}

