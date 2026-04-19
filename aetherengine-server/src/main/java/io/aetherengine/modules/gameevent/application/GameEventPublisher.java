package io.aetherengine.modules.gameevent.application;

import io.aetherengine.modules.gameevent.api.GameEventResponse;
import io.aetherengine.modules.gameevent.domain.GameEvent;

public interface GameEventPublisher {

    GameEventResponse publish(GameEvent gameEvent);
}

