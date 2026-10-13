package com.example.fleet.model;

import java.time.Instant;

public record TelemetryResponse(
        String status,
        String message,
        String vehicleId,
        Instant receivedAt,
        boolean emergency
) {}
