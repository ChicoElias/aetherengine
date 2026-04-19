package io.aetherengine.modules.gameevent.infrastructure;

public final class SessionTopicNames {

    private SessionTopicNames() {
    }

    public static String roomTopic(String roomId) {
        return "/topic/rooms/" + roomId;
    }

    public static String sessionTopic(String sessionId) {
        return "/topic/sessions/" + sessionId;
    }

    public static String eventsTopic(String sessionId) {
        return sessionTopic(sessionId) + "/events";
    }

    public static String telemetryTopic(String sessionId) {
        return sessionTopic(sessionId) + "/telemetry";
    }
}
