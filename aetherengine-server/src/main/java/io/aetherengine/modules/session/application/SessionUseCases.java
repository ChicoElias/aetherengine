package io.aetherengine.modules.session.application;

import io.aetherengine.modules.player.api.PlayerConnectionResponse;
import io.aetherengine.modules.session.api.SessionDetailResponse;
import io.aetherengine.modules.session.api.CreateSessionRequest;
import io.aetherengine.modules.session.api.JoinSessionRequest;
import io.aetherengine.modules.session.api.LeaveSessionRequest;
import io.aetherengine.modules.session.api.SessionSummaryResponse;
import io.aetherengine.modules.telemetry.api.SessionTelemetryResponse;

import java.util.List;

public interface SessionUseCases {

    SessionDetailResponse createSession(CreateSessionRequest request);

    List<SessionSummaryResponse> listActiveSessions();

    SessionDetailResponse getSession(String sessionId);

    PlayerConnectionResponse joinSession(String sessionId, JoinSessionRequest request);

    void leaveSession(String sessionId, LeaveSessionRequest request);

    SessionTelemetryResponse getSessionTelemetry(String sessionId);
}
