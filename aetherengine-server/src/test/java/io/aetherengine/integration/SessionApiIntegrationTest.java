package io.aetherengine.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SessionApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsListsAndInspectsSessions() throws Exception {
        String createResponse = mockMvc.perform(post("/api/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomName": "Arena Gamma",
                                  "maxPlayers": 6
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomName").value("Arena Gamma"))
                .andExpect(jsonPath("$.lifecycle").value("ACTIVE"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode createdSession = objectMapper.readTree(createResponse);
        String sessionId = createdSession.get("sessionId").asText();

        mockMvc.perform(get("/api/v1/sessions/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sessionId").value(sessionId))
                .andExpect(jsonPath("$[0].roomName").value("Arena Gamma"))
                .andExpect(jsonPath("$[0].maxPlayers").value(6));

        mockMvc.perform(get("/api/v1/sessions/{sessionId}", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionId))
                .andExpect(jsonPath("$.roomName").value("Arena Gamma"))
                .andExpect(jsonPath("$.maxPlayers").value(6))
                .andExpect(jsonPath("$.connectedPlayers").value(0));
    }

    @Test
    void exposesBasicSessionTelemetry() throws Exception {
        String createResponse = mockMvc.perform(post("/api/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomName": "Arena Delta",
                                  "maxPlayers": 10
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String sessionId = objectMapper.readTree(createResponse).get("sessionId").asText();

        String telemetryResponse = mockMvc.perform(get("/api/v1/sessions/{sessionId}/telemetry", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(sessionId))
                .andExpect(jsonPath("$.connectedPlayers").value(0))
                .andExpect(jsonPath("$.roomCapacity").value(10))
                .andExpect(jsonPath("$.availableSlots").value(10))
                .andExpect(jsonPath("$.publishedEvents").value(0))
                .andExpect(jsonPath("$.failedEvents").value(0))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode telemetry = objectMapper.readTree(telemetryResponse);
        assertThat(telemetry.get("activeSessions").asLong()).isGreaterThanOrEqualTo(1);

        mockMvc.perform(get("/api/v1/telemetry/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeSessions").isNumber())
                .andExpect(jsonPath("$.activeRooms").isNumber())
                .andExpect(jsonPath("$.connectedPlayers").value(0))
                .andExpect(jsonPath("$.totalCapacity").isNumber())
                .andExpect(jsonPath("$.publishedEvents").isNumber())
                .andExpect(jsonPath("$.failedEvents").isNumber());
    }

    @Test
    void joinsAndLeavesSessionWithPresenceCounts() throws Exception {
        String createResponse = mockMvc.perform(post("/api/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomName": "Arena Presence",
                                  "maxPlayers": 3
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String sessionId = objectMapper.readTree(createResponse).get("sessionId").asText();

        String joinResponse = mockMvc.perform(post("/api/v1/sessions/{sessionId}/join", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "Player One"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Player One"))
                .andExpect(jsonPath("$.sessionId").value(sessionId))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String connectionId = objectMapper.readTree(joinResponse).get("connectionId").asText();

        mockMvc.perform(get("/api/v1/sessions/{sessionId}", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectedPlayers").value(1));

        mockMvc.perform(get("/api/v1/sessions/{sessionId}/telemetry", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectedPlayers").value(1))
                .andExpect(jsonPath("$.availableSlots").value(2));

        mockMvc.perform(get("/api/v1/telemetry/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectedPlayers").value(1));

        mockMvc.perform(post("/api/v1/sessions/{sessionId}/leave", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "connectionId": "%s"
                                }
                                """.formatted(connectionId)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/sessions/{sessionId}", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectedPlayers").value(0));

        mockMvc.perform(get("/api/v1/telemetry/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectedPlayers").value(0));
    }

    @Test
    void publishesAndInspectsRecentSessionEvents() throws Exception {
        String createResponse = mockMvc.perform(post("/api/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomName": "Arena Events",
                                  "maxPlayers": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String sessionId = objectMapper.readTree(createResponse).get("sessionId").asText();

        mockMvc.perform(post("/api/v1/sessions/{sessionId}/events", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerId": "player-alpha",
                                  "type": "player.move",
                                  "payload": {
                                    "x": 144,
                                    "y": 88
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId").value(sessionId))
                .andExpect(jsonPath("$.playerId").value("player-alpha"))
                .andExpect(jsonPath("$.type").value("player.move"))
                .andExpect(jsonPath("$.payloadSummary").value("{\"x\":144,\"y\":88}"));

        mockMvc.perform(get("/api/v1/sessions/{sessionId}/events", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sessionId").value(sessionId))
                .andExpect(jsonPath("$[0].type").value("player.move"))
                .andExpect(jsonPath("$[0].payloadSummary").value("{\"x\":144,\"y\":88}"));
    }

    @Test
    void runsLocalSimulatorAgainstASession() throws Exception {
        String createResponse = mockMvc.perform(post("/api/v1/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roomName": "Arena Simulator",
                                  "maxPlayers": 8
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String sessionId = objectMapper.readTree(createResponse).get("sessionId").asText();

        mockMvc.perform(post("/api/v1/sessions/{sessionId}/simulator/runs", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "simulatedPlayers": 3,
                                  "totalEvents": 9,
                                  "burstSize": 2,
                                  "burstIntervalMs": 0,
                                  "eventType": "simulator.test"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessionId").value(sessionId))
                .andExpect(jsonPath("$.simulatedPlayers").value(3))
                .andExpect(jsonPath("$.requestedEvents").value(9))
                .andExpect(jsonPath("$.publishedEvents").value(9))
                .andExpect(jsonPath("$.failedEvents").value(0))
                .andExpect(jsonPath("$.eventType").value("simulator.test"));

        mockMvc.perform(get("/api/v1/sessions/{sessionId}/telemetry", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.connectedPlayers").value(0))
                .andExpect(jsonPath("$.publishedEvents").value(9))
                .andExpect(jsonPath("$.failedEvents").value(0))
                .andExpect(jsonPath("$.averageEventLatencyMs").isNumber())
                .andExpect(jsonPath("$.p95EventLatencyMs").isNumber())
                .andExpect(jsonPath("$.p99EventLatencyMs").isNumber());

        mockMvc.perform(get("/api/v1/sessions/{sessionId}/events?limit=20", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(9))
                .andExpect(jsonPath("$[0].type").value("simulator.test"));
    }
}
