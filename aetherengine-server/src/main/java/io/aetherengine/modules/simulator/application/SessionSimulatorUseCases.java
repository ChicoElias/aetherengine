package io.aetherengine.modules.simulator.application;

import io.aetherengine.modules.simulator.api.RunSimulatorRequest;
import io.aetherengine.modules.simulator.api.SimulatorRunResponse;

public interface SessionSimulatorUseCases {

    SimulatorRunResponse run(String sessionId, RunSimulatorRequest request);
}
