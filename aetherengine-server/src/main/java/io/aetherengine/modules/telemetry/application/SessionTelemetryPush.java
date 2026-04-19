package io.aetherengine.modules.telemetry.application;

public interface SessionTelemetryPush {

    void publishSessionSnapshot(String sessionId);

    void publishSessionSnapshotNow(String sessionId);
}
