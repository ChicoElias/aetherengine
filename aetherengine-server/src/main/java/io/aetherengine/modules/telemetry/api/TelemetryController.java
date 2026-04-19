package io.aetherengine.modules.telemetry.api;

import io.aetherengine.modules.telemetry.application.TelemetrySnapshotView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/telemetry")
public class TelemetryController {

    private final TelemetrySnapshotView telemetrySnapshotView;

    public TelemetryController(TelemetrySnapshotView telemetrySnapshotView) {
        this.telemetrySnapshotView = telemetrySnapshotView;
    }

    @GetMapping("/overview")
    public TelemetryOverviewResponse overview() {
        return telemetrySnapshotView.overview();
    }
}

