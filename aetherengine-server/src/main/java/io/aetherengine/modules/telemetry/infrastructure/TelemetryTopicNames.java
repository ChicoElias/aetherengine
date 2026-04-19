package io.aetherengine.modules.telemetry.infrastructure;

public final class TelemetryTopicNames {

    private TelemetryTopicNames() {
    }

    public static String overviewTopic() {
        return "/topic/telemetry/overview";
    }
}
