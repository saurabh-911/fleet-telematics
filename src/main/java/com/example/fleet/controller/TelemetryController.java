package com.example.fleet.controller;

import com.example.fleet.model.TelemetryRecord;
import com.example.fleet.model.TelemetryRequest;
import com.example.fleet.model.TelemetryResponse;
import com.example.fleet.service.TelemetryService;
import com.example.fleet.service.TelemetryFeed;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {
    private final TelemetryService telemetryService;
    private final TelemetryFeed telemetryFeed;

    public TelemetryController(TelemetryService telemetryService, TelemetryFeed telemetryFeed) {
        this.telemetryService = telemetryService;
        this.telemetryFeed = telemetryFeed;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TelemetryResponse ingest(@Valid @RequestBody TelemetryRequest request) {
        TelemetryRecord record = telemetryService.ingest(request);
        return new TelemetryResponse("SUCCESS", "Telemetry captured",
                record.vehicleId(), record.receivedAt(), record.emergency());
    }

    @GetMapping("/recent")
    public List<TelemetryRecord> recent(@RequestParam(defaultValue = "100") int limit) {
        return telemetryFeed.recent(Math.min(Math.max(limit, 1), 200));
    }
}
