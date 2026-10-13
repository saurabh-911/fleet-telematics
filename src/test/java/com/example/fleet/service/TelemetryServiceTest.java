package com.example.fleet.service;

import com.example.fleet.config.FleetProperties;
import com.example.fleet.model.Coordinates;
import com.example.fleet.model.TelemetryRecord;
import com.example.fleet.model.TelemetryRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TelemetryServiceTest {
    @Test
    void normalTelemetryIsArchivedWithoutEmergencyEvent() {
        TelemetryArchive archive = mock(TelemetryArchive.class);
        EmergencyEventPublisher publisher = mock(EmergencyEventPublisher.class);
        FleetProperties properties = new FleetProperties();
        TelemetryService service = new TelemetryService(archive, publisher, properties);

        TelemetryRecord result = service.ingest(new TelemetryRequest(
                "TRUCK-01", 70, 90.0, 60, "OPERATIONAL", new Coordinates(21.1458, 79.0882)));

        assertFalse(result.emergency());
        verify(archive).archive(result);
        verifyNoInteractions(publisher);
    }

    @Test
    void hotEnginePublishesEmergency() {
        TelemetryArchive archive = mock(TelemetryArchive.class);
        EmergencyEventPublisher publisher = mock(EmergencyEventPublisher.class);
        TelemetryService service = new TelemetryService(archive, publisher, new FleetProperties());

        TelemetryRecord result = service.ingest(new TelemetryRequest(
                "TRUCK-02", 70, 110.0, 60, "OPERATIONAL", new Coordinates(21.1458, 79.0882)));

        assertTrue(result.emergency());
        verify(archive).archive(result);
        verify(publisher).publish(result);
    }

    @Test
    void crashedStatusPublishesEmergency() {
        TelemetryArchive archive = mock(TelemetryArchive.class);
        EmergencyEventPublisher publisher = mock(EmergencyEventPublisher.class);
        TelemetryService service = new TelemetryService(archive, publisher, new FleetProperties());

        TelemetryRecord result = service.ingest(new TelemetryRequest(
                "TRUCK-03", 0, 90.0, 60, " crashed ", new Coordinates(21.1458, 79.0882)));

        assertTrue(result.emergency());
        assertEquals("CRASHED", result.status());
        verify(publisher).publish(result);
    }
}
