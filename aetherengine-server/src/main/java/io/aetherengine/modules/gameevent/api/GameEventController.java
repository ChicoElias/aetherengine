package io.aetherengine.modules.gameevent.api;

import io.aetherengine.modules.gameevent.application.GameEventUseCases;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/events")
public class GameEventController {

    private final GameEventUseCases gameEventUseCases;

    public GameEventController(GameEventUseCases gameEventUseCases) {
        this.gameEventUseCases = gameEventUseCases;
    }

    @PostMapping
    public ResponseEntity<GameEventResponse> publishEvent(@PathVariable String sessionId,
                                                          @Valid @RequestBody PublishGameEventRequest request) {
        GameEventResponse response = gameEventUseCases.publishEvent(sessionId, request);
        return ResponseEntity.created(URI.create("/api/v1/sessions/" + sessionId + "/events/" + response.eventId()))
                .body(response);
    }

    @GetMapping
    public List<GameEventResponse> recentEvents(@PathVariable String sessionId,
                                                @RequestParam(defaultValue = "20") int limit) {
        return gameEventUseCases.recentEvents(sessionId, limit);
    }
}
