package com.example.fleet.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.eventbridge.EventBridgeClient;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
@ConditionalOnProperty(
        prefix = "fleet.aws",
        name = "enabled",
        havingValue = "true"
)
public class AwsClientConfig {

    @Bean
    S3Client s3Client(FleetProperties properties) {
        return S3Client.builder()
                .region(Region.of(properties.getAws().getRegion()))
                .build();
    }

    @Bean
    EventBridgeClient eventBridgeClient(FleetProperties properties) {
        return EventBridgeClient.builder()
                .region(Region.of(properties.getAws().getRegion()))
                .build();
    }
}