package com.example.fleet.service;

import com.example.fleet.model.TelemetryRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(prefix = "fleet.aws", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoopEmergencyEventPublisher implements EmergencyEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(NoopEmergencyEventPublisher.class);

    @Override
    public void publish(TelemetryRecord record) {
        log.warn("LOCAL DEMO: emergency detected for vehicle {} at {}. AWS EventBridge is disabled.",
                record.vehicleId(), record.receivedAt());
    }
}
