package io.aetherengine.modules.telemetry.application;

import io.aetherengine.modules.telemetry.api.SessionTelemetryResponse;
import io.aetherengine.modules.telemetry.api.TelemetryOverviewResponse;

import java.util.Optional;

public interface TelemetrySnapshotView {

    Optional<SessionTelemetryResponse> currentSnapshot(String sessionId);

    TelemetryOverviewResponse overview();
}
