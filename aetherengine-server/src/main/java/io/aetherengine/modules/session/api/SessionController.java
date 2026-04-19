package io.aetherengine.modules.session.api;

import io.aetherengine.modules.player.api.PlayerConnectionResponse;
import io.aetherengine.modules.session.application.SessionUseCases;
import io.aetherengine.modules.telemetry.api.SessionTelemetryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sessions")
public class SessionController {

    private final SessionUseCases sessionUseCases;

    public SessionController(SessionUseCases sessionUseCases) {
        this.sessionUseCases = sessionUseCases;
    }

    @PostMapping
    public ResponseEntity<SessionDetailResponse> createSession(@Valid @RequestBody CreateSessionRequest request) {
        SessionDetailResponse response = sessionUseCases.createSession(request);

        return ResponseEntity.created(URI.create("/api/v1/sessions/" + response.sessionId()))
                .body(response);
    }

    @GetMapping("/active")
    public List<SessionSummaryResponse> listActiveSessions() {
        return sessionUseCases.listActiveSessions();
    }

    @GetMapping("/{sessionId}")
    public SessionDetailResponse getSession(@PathVariable String sessionId) {
        return sessionUseCases.getSession(sessionId);
    }

    @PostMapping("/{sessionId}/join")
    public PlayerConnectionResponse joinSession(@PathVariable String sessionId,
                                                @Valid @RequestBody JoinSessionRequest request) {
        return sessionUseCases.joinSession(sessionId, request);
    }

    @PostMapping("/{sessionId}/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveSession(@PathVariable String sessionId,
                             @Valid @RequestBody LeaveSessionRequest request) {
        sessionUseCases.leaveSession(sessionId, request);
    }

    @GetMapping("/{sessionId}/telemetry")
    public SessionTelemetryResponse getSessionTelemetry(@PathVariable String sessionId) {
        return sessionUseCases.getSessionTelemetry(sessionId);
    }
}
