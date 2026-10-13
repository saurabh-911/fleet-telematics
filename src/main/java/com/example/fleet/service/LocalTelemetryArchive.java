package com.example.fleet.service;

import com.example.fleet.config.FleetProperties;
import com.example.fleet.model.TelemetryRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Service
@ConditionalOnProperty(prefix = "fleet.aws", name = "enabled", havingValue = "false", matchIfMissing = true)
public class LocalTelemetryArchive implements TelemetryArchive {
    private static final Logger log = LoggerFactory.getLogger(LocalTelemetryArchive.class);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd")
            .withZone(ZoneOffset.UTC);
    private final ObjectMapper mapper;
    private final Path logDirectory;
    private final Object writeLock = new Object();

    public LocalTelemetryArchive(ObjectMapper mapper, FleetProperties properties) {
        this.mapper = mapper;
        this.logDirectory = Path.of(properties.getLogDirectory()).toAbsolutePath().normalize();
    }

    @Override
    public void archive(TelemetryRecord record) {
        synchronized (writeLock) {
            try {
                Path directory = logDirectory.resolve(DATE.format(record.receivedAt()));
                Files.createDirectories(directory);
                Path file = directory.resolve("telemetry.jsonl");
                Files.writeString(file, mapper.writeValueAsString(record) + System.lineSeparator(),
                        StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                log.info("Archived telemetry locally: vehicleId={}, file={}", record.vehicleId(), file);
            } catch (IOException e) {
                throw new IllegalStateException("Could not write telemetry to local log storage", e);
            }
        }
    }
}
