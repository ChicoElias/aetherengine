package io.aetherengine.modules.gameevent.application;

import io.aetherengine.modules.gameevent.api.GameEventResponse;
import io.aetherengine.modules.gameevent.api.PublishGameEventRequest;

import java.util.List;

public interface GameEventUseCases {

    GameEventResponse publishEvent(String sessionId, PublishGameEventRequest request);

    List<GameEventResponse> recentEvents(String sessionId, int limit);
}

