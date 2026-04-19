package io.aetherengine.modules.telemetry.infrastructure;

import io.aetherengine.modules.telemetry.application.OverviewTelemetryPush;
import io.aetherengine.modules.telemetry.application.TelemetrySnapshotView;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class StompOverviewTelemetryPublisher implements OverviewTelemetryPush {

    private static final long MIN_PUBLISH_INTERVAL_MILLIS = 250L;

    private final TelemetrySnapshotView telemetrySnapshotView;
    private final SimpMessagingTemplate messagingTemplate;

    private long lastPublishedAt;

    public StompOverviewTelemetryPublisher(TelemetrySnapshotView telemetrySnapshotView,
                                           SimpMessagingTemplate messagingTemplate) {
        this.telemetrySnapshotView = telemetrySnapshotView;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void publishOverview() {
        publish(false);
    }

    @Override
    public void publishOverviewNow() {
        publish(true);
    }

    private void publish(boolean force) {
        if (!shouldPublish(force)) {
            return;
        }

        messagingTemplate.convertAndSend(
                TelemetryTopicNames.overviewTopic(),
                telemetrySnapshotView.overview()
        );
    }

    private synchronized boolean shouldPublish(boolean force) {
        long now = System.currentTimeMillis();
        if (force || now - lastPublishedAt >= MIN_PUBLISH_INTERVAL_MILLIS) {
            lastPublishedAt = now;
            return true;
        }

        return false;
    }
}
