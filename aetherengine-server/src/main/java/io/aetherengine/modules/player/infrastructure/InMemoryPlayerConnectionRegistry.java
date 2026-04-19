package io.aetherengine.modules.player.infrastructure;

import io.aetherengine.modules.player.application.PlayerPresenceTracker;
import io.aetherengine.modules.player.domain.ActivePlayerPresence;
import io.aetherengine.modules.player.domain.Player;
import io.aetherengine.modules.player.domain.PlayerConnection;
import io.aetherengine.modules.player.domain.PlayerConnectionState;
import io.aetherengine.shared.ids.IdGenerator;
import io.aetherengine.shared.time.TimeProvider;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryPlayerConnectionRegistry implements PlayerPresenceTracker {

    private final Map<String, ActivePlayerPresence> connections = new ConcurrentHashMap<>();

    private final IdGenerator idGenerator;
    private final TimeProvider timeProvider;

    public InMemoryPlayerConnectionRegistry(IdGenerator idGenerator, TimeProvider timeProvider) {
        this.idGenerator = idGenerator;
        this.timeProvider = timeProvider;
    }

    @Override
    public ActivePlayerPresence joinSession(String sessionId, String displayName, int maxPlayers) {
        if (connectedPlayersForSession(sessionId) >= maxPlayers) {
            throw new IllegalArgumentException("Session is full");
        }

        Instant now = timeProvider.now();
        Player player = new Player(
                idGenerator.nextId(),
                displayName,
                sessionId,
                now
        );
        PlayerConnection connection = new PlayerConnection(
                idGenerator.nextId(),
                player.playerId(),
                sessionId,
                PlayerConnectionState.CONNECTED,
                now,
                now
        );

        ActivePlayerPresence presence = new ActivePlayerPresence(player, connection);
        connections.put(connection.connectionId(), presence);
        return presence;
    }

    @Override
    public void leaveSession(String sessionId, String connectionId) {
        ActivePlayerPresence presence = connections.get(connectionId);
        if (presence == null || !sessionId.equals(presence.connection().sessionId())) {
            throw new NoSuchElementException("Player connection not found for session: " + sessionId);
        }

        connections.remove(connectionId);
    }

    @Override
    public int connectedPlayersForSession(String sessionId) {
        return (int) connections.values()
                .stream()
                .filter(connection -> sessionId.equals(connection.connection().sessionId()))
                .count();
    }

    @Override
    public int totalConnectedPlayers() {
        return connections.size();
    }
}
