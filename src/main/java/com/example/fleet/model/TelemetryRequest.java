package com.example.fleet.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TelemetryRequest(
        @NotBlank @Size(max = 80) String vehicleId,
        @NotNull @Min(0) @Max(300) Integer speed,
        @NotNull @Min(-50) @Max(250) Double engineTemp,
        @NotNull @Min(0) @Max(100) Integer fuelLevel,
        @NotBlank @Size(max = 30) String status,
        @NotNull @Valid Coordinates coordinates
) {}
