package com.example.fleet.service;

import com.example.fleet.config.FleetProperties;
import com.example.fleet.model.TelemetryRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;
import software.amazon.awssdk.services.eventbridge.model.PutEventsRequest;
import software.amazon.awssdk.services.eventbridge.model.PutEventsRequestEntry;
import software.amazon.awssdk.services.eventbridge.model.PutEventsResponse;

@Service
@ConditionalOnProperty(prefix = "fleet.aws", name = "enabled", havingValue = "true")
public class EventBridgeEmergencyEventPublisher implements EmergencyEventPublisher {
    private final EventBridgeClient eventBridge;
    private final FleetProperties properties;
    private final ObjectMapper mapper;

    public EventBridgeEmergencyEventPublisher(EventBridgeClient eventBridge,
                                              FleetProperties properties,
                                              ObjectMapper mapper) {
        this.eventBridge = eventBridge;
        this.properties = properties;
        this.mapper = mapper;
    }

    @Override
    public void publish(TelemetryRecord record) {
        try {
            String detail = mapper.writeValueAsString(record);
            PutEventsResponse response = eventBridge.putEvents(PutEventsRequest.builder()
                    .entries(PutEventsRequestEntry.builder()
                            .source("com.fleet.telemetry")
                            .detailType("VehicleEmergencyAlert")
                            .detail(detail)
                            .eventBusName(properties.getAws().getEventBusName())
                            .build())
                    .build());
            if (response.failedEntryCount() != null && response.failedEntryCount() > 0) {
                throw new IllegalStateException("EventBridge rejected one or more entries: " + response.entries());
            }
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize emergency event", e);
        }
    }
}
