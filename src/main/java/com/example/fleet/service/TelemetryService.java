package com.example.fleet.service;

import com.example.fleet.config.FleetProperties;
import com.example.fleet.model.TelemetryRecord;
import com.example.fleet.model.TelemetryRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;

@Service
public class TelemetryService {
    private final TelemetryArchive archive;
    private final EmergencyEventPublisher eventPublisher;
    private final FleetProperties properties;
    private final TelemetryFeed feed;

    public TelemetryService(TelemetryArchive archive,
                            EmergencyEventPublisher eventPublisher,
                            FleetProperties properties) {
        this(archive, eventPublisher, properties, new TelemetryFeed());
    }

    @Autowired
    public TelemetryService(TelemetryArchive archive,
                            EmergencyEventPublisher eventPublisher,
                            FleetProperties properties,
                            TelemetryFeed feed) {
        this.archive = archive;
        this.eventPublisher = eventPublisher;
        this.properties = properties;
        this.feed = feed;
    }

    public TelemetryRecord ingest(TelemetryRequest request) {
        String normalizedStatus = request.status().trim().toUpperCase(Locale.ROOT);
        boolean emergency = request.engineTemp() > properties.getEngineTemperatureThreshold()
                || normalizedStatus.equals("CRASHED");

        TelemetryRecord record = new TelemetryRecord(
                request.vehicleId().trim(),
                request.speed(),
                request.engineTemp(),
                request.fuelLevel(),
                normalizedStatus,
                request.coordinates(),
                Instant.now(),
                emergency
        );

        // Archive first so a successful response means the archive step completed.
        archive.archive(record);
        feed.add(record);
        if (emergency) {
            eventPublisher.publish(record);
        }
        return record;
    }
}
