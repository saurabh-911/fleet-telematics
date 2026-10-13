package com.example.fleet.service;

import com.example.fleet.model.TelemetryRecord;

public interface EmergencyEventPublisher {
    void publish(TelemetryRecord record);
}
