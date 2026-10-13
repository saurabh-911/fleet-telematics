package com.example.fleet.service;

import com.example.fleet.config.FleetProperties;
import com.example.fleet.model.TelemetryRecord;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@ConditionalOnProperty(prefix = "fleet.aws", name = "enabled", havingValue = "true")
public class S3TelemetryArchive implements TelemetryArchive {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("'year='yyyy/'month='MM/'day='dd")
            .withZone(ZoneOffset.UTC);
    private final S3Client s3;
    private final FleetProperties properties;
    private final ObjectMapper mapper;

    public S3TelemetryArchive(S3Client s3, FleetProperties properties, ObjectMapper mapper) {
        this.s3 = s3;
        this.properties = properties;
        this.mapper = mapper;
    }

    @Override
    public void archive(TelemetryRecord record) {
        String bucket = properties.getAws().getS3Bucket();
        if (bucket == null || bucket.isBlank()) {
            throw new IllegalStateException("FLEET_AWS_S3_BUCKET must be set when AWS integration is enabled");
        }
        try {
            String prefix = properties.getAws().getS3Prefix();
            String key = (prefix == null || prefix.isBlank() ? "" : prefix.replaceAll("^/+|/+$", "") + "/")
                    + DATE.format(record.receivedAt()) + "/" + record.vehicleId() + "-" + UUID.randomUUID() + ".json";
            byte[] body = mapper.writeValueAsBytes(record);
            s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key)
                    .contentType("application/json").build(), RequestBody.fromBytes(body));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize telemetry for S3", e);
        }
    }
}
