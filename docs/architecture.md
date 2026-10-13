# Architecture

## Runtime flow

1. The simulator sends JSON telemetry to `POST /api/telemetry`.
2. Bean Validation rejects missing, blank, out-of-range, or malformed fields with HTTP 400.
3. `TelemetryService` normalizes the vehicle ID and status, stamps `receivedAt` in UTC, and evaluates emergency status.
4. With AWS disabled, `LocalTelemetryArchive` appends one JSON object per line to `FLEET_LOG_DIRECTORY/yyyy/MM/dd/telemetry.jsonl`.
5. With AWS enabled, `S3TelemetryArchive` writes one uniquely named JSON object to the configured bucket and prefix instead.
6. Emergency records invoke the configured publisher. Local mode logs the event; AWS mode publishes an EventBridge event with source `com.fleet.telemetry` and detail type `VehicleEmergencyAlert`.

The archive runs synchronously before the API returns HTTP 202. A failed archive or EventBridge publish is surfaced as an error. AWS mode is intentionally optional and is disabled by default.

## Notification boundary

SNS is not called by the application. An AWS administrator must create an EventBridge rule matching the event source/detail type, attach an SNS target, grant the required target permissions, and confirm the subscription. Delivery is therefore an AWS configuration concern, not proof of successful HTTP ingestion.

## Scaling boundary

Local JSONL storage is instance-local and writes are serialized only within one JVM. It is suitable for local development or a single EC2 instance with separately managed EBS. For multiple instances behind an ALB, enable S3 mode; this version does not provide deduplication, batching, retries, queues, or a centralized database.