package io.aetherengine.modules.simulator.api;

import io.aetherengine.modules.simulator.application.SessionSimulatorUseCases;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/simulator")
public class SimulatorController {

    private final SessionSimulatorUseCases sessionSimulatorUseCases;

    public SimulatorController(SessionSimulatorUseCases sessionSimulatorUseCases) {
        this.sessionSimulatorUseCases = sessionSimulatorUseCases;
    }

    @PostMapping("/runs")
    public ResponseEntity<SimulatorRunResponse> runSimulation(@PathVariable String sessionId,
                                                              @Valid @RequestBody RunSimulatorRequest request) {
        SimulatorRunResponse response = sessionSimulatorUseCases.run(sessionId, request);
        return ResponseEntity.created(URI.create("/api/v1/sessions/" + sessionId + "/simulator/runs/" + response.runId()))
                .body(response);
    }
}
