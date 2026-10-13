package com.example.fleet.controller;

import com.example.fleet.model.TelemetryRecord;
import com.example.fleet.model.TelemetryRequest;
import com.example.fleet.model.TelemetryResponse;
import com.example.fleet.service.TelemetryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {
    private final TelemetryService telemetryService;

    public TelemetryController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TelemetryResponse ingest(@Valid @RequestBody TelemetryRequest request) {
        TelemetryRecord record = telemetryService.ingest(request);
        return new TelemetryResponse("SUCCESS", "Telemetry captured",
                record.vehicleId(), record.receivedAt(), record.emergency());
    }
}
