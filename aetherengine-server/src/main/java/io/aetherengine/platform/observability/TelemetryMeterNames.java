package io.aetherengine.platform.observability;

public final class TelemetryMeterNames {

    public static final String ACTIVE_SESSIONS = "aetherengine.sessions.active";
    public static final String CONNECTED_PLAYERS = "aetherengine.players.connected";
    public static final String EVENT_LATENCY = "aetherengine.events.latency";
    public static final String EVENT_FAILURES = "aetherengine.events.failed";
    public static final String EVENTS_PUBLISHED = "aetherengine.events.published";

    private TelemetryMeterNames() {
    }
}

