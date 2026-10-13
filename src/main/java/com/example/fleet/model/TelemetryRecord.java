package com.example.fleet.model;

import java.time.Instant;

public record TelemetryRecord(
        String vehicleId,
        int speed,
        double engineTemp,
        int fuelLevel,
        String status,
        Coordinates coordinates,
        Instant receivedAt,
        boolean emergency
) {}
