package io.aetherengine.modules.telemetry.infrastructure;

import io.aetherengine.modules.gameevent.infrastructure.SessionTopicNames;
import io.aetherengine.modules.telemetry.application.SessionTelemetryPush;
import io.aetherengine.modules.telemetry.application.TelemetrySnapshotView;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class StompSessionTelemetryPublisher implements SessionTelemetryPush {

    private static final long MIN_PUBLISH_INTERVAL_MILLIS = 200L;

    private final TelemetrySnapshotView telemetrySnapshotView;
    private final SimpMessagingTemplate messagingTemplate;
    private final Map<String, Long> lastPublishedAt = new HashMap<>();

    public StompSessionTelemetryPublisher(TelemetrySnapshotView telemetrySnapshotView,
                                          SimpMessagingTemplate messagingTemplate) {
        this.telemetrySnapshotView = telemetrySnapshotView;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void publishSessionSnapshot(String sessionId) {
        publishSnapshot(sessionId, false);
    }

    @Override
    public void publishSessionSnapshotNow(String sessionId) {
        publishSnapshot(sessionId, true);
    }

    private void publishSnapshot(String sessionId, boolean force) {
        if (!shouldPublish(sessionId, force)) {
            return;
        }

        telemetrySnapshotView.currentSnapshot(sessionId)
                .ifPresent(snapshot -> messagingTemplate.convertAndSend(
                        SessionTopicNames.telemetryTopic(sessionId),
                        snapshot
                ));
    }

    private synchronized boolean shouldPublish(String sessionId, boolean force) {
        long now = System.currentTimeMillis();
        Long lastPublished = lastPublishedAt.get(sessionId);

        if (force || lastPublished == null || now - lastPublished >= MIN_PUBLISH_INTERVAL_MILLIS) {
            lastPublishedAt.put(sessionId, now);
            return true;
        }

        return false;
    }
}
