package io.aetherengine.modules.player.application;

import io.aetherengine.modules.player.domain.ActivePlayerPresence;

public interface PlayerPresenceTracker {

    ActivePlayerPresence joinSession(String sessionId, String displayName, int maxPlayers);

    void leaveSession(String sessionId, String connectionId);

    int connectedPlayersForSession(String sessionId);

    int totalConnectedPlayers();
}
