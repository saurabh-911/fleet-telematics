# Real-Time IoT Fleet Telematics Platform (Spring Boot)

Java 25 + Spring Boot REST ingestion service with local JSONL archival by default and optional AWS S3/EventBridge integration.

## Architecture

Vehicle simulator -> Spring Boot REST API -> validation -> one configured archive (local JSONL or S3). Emergency records also publish to EventBridge when AWS mode is enabled, where an EventBridge rule can target SNS.

AWS mode replaces local archival; it does not write both destinations.

## Prerequisites

- JDK 25
- Maven 3.9+
- Node.js 18+ (only for the included simulator)
- AWS account for cloud integration (optional for local development)

## 1. Run locally (no AWS account required)

```bash
mvn spring-boot:run
```

The app listens on `http://localhost:8080`. Local telemetry is appended to `./logs/yyyy/MM/dd/telemetry.jsonl`. Emergency events are logged to the application console.

Health check:

```bash
curl http://localhost:8080/health
```

Submit sample telemetry:

```bash
curl -i -X POST http://localhost:8080/api/telemetry \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId":"TRUCK-01",
    "speed":72,
    "engineTemp":92.5,
    "fuelLevel":65,
    "status":"OPERATIONAL",
    "coordinates":{"lat":21.1458,"lng":79.0882}
  }'
```

Trigger an emergency:

```bash
curl -i -X POST http://localhost:8080/api/telemetry \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId":"TRUCK-99",
    "speed":0,
    "engineTemp":115,
    "fuelLevel":25,
    "status":"OPERATIONAL",
    "coordinates":{"lat":21.1458,"lng":79.0882}
  }'
```

Validation failures return HTTP 400. A successful ingestion returns HTTP 202.

## 2. Run the simulator

In a second terminal:

```bash
node simulator/simulator.js
```

To target a deployed ALB:

```bash
TARGET_URL=http://YOUR-ALB-DNS-NAME/api/telemetry node simulator/simulator.js
```

On Windows PowerShell:

```powershell
$env:TARGET_URL="http://YOUR-ALB-DNS-NAME/api/telemetry"
node .\simulator\simulator.js
```

This basic simulator sends one request per second. It is a functional smoke test, not a high-volume load-testing tool.

## 3. Enable AWS integration

AWS mode is disabled by default. Create an S3 bucket, an EventBridge event bus/rule, and an SNS topic/subscription in the same AWS region before enabling it. Set the rule's event pattern to:

```json
{
  "source": ["com.fleet.telemetry"],
  "detail-type": ["VehicleEmergencyAlert"]
}
```

Set the EventBridge rule target to the SNS topic. Confirm the SNS email subscription.

Run with these environment variables:

Linux/macOS:

```bash
export FLEET_AWS_ENABLED=true
export AWS_REGION=ap-south-1
export FLEET_AWS_S3_BUCKET=YOUR-UNIQUE-BUCKET-NAME
export FLEET_AWS_S3_PREFIX=telemetry
export FLEET_EVENT_BUS_NAME=default
mvn spring-boot:run
```

Windows PowerShell:

```powershell
$env:FLEET_AWS_ENABLED="true"
$env:AWS_REGION="ap-south-1"
$env:FLEET_AWS_S3_BUCKET="YOUR-UNIQUE-BUCKET-NAME"
$env:FLEET_AWS_S3_PREFIX="telemetry"
$env:FLEET_EVENT_BUS_NAME="default"
mvn spring-boot:run
```

The AWS SDK uses its default credential provider chain. On EC2, attach an IAM instance profile; do not put access keys in source code. The role needs `s3:PutObject` scoped to the bucket/prefix and `events:PutEvents` for the selected event bus. For Session Manager access, add the permissions required by SSM. The EventBridge rule needs permission to publish to SNS; configure and verify its target policy. An application event does not guarantee notification delivery until the rule, target, topic policy, and subscription are configured and confirmed.

## 4. Tests and package

```bash
mvn test
mvn clean package
java -jar target/fleet-telematics-0.0.1-SNAPSHOT.jar
```

## 5. Configuration reference

Copy `.env.example` as a reference for environment variables. Do not commit a file containing real credentials or bucket names that should remain private.

| Variable                      | Default      | Meaning                                               |
| ----------------------------- | ------------ | ----------------------------------------------------- |
| `SERVER_PORT`                 | `8080`       | HTTP port                                             |
| `FLEET_LOG_DIRECTORY`         | `./logs`     | Local JSONL root when AWS mode is disabled            |
| `FLEET_ENGINE_TEMP_THRESHOLD` | `105`        | Emergency threshold, strictly greater than this value |
| `FLEET_AWS_ENABLED`           | `false`      | Selects S3/EventBridge mode                           |
| `AWS_REGION`                  | `ap-south-1` | AWS SDK region                                        |
| `FLEET_AWS_S3_BUCKET`         | empty        | Required when AWS mode is enabled                     |
| `FLEET_AWS_S3_PREFIX`         | `telemetry`  | S3 key prefix                                         |
| `FLEET_EVENT_BUS_NAME`        | `default`    | EventBridge event bus                                 |

Emergency records are those with `engineTemp > FLEET_ENGINE_TEMP_THRESHOLD` or status `CRASHED` (case-insensitive after trimming). The API accepts valid records only after the selected archive succeeds; an AWS failure returns an error rather than a false success.

## 6. AWS deployment outline

1. Build the JAR with `mvn clean package`.
2. Launch an Amazon Linux 2023 EC2 instance with JDK 25 installed, an IAM instance profile, and an EBS volume mounted for persistent logs.
3. Copy the JAR and run it as a `systemd` service on port 8080.
4. Configure the ALB target group to forward to port 8080 and use `/health` as its health check path.
5. Bake a tested AMI or use a launch template with repeatable user data.
6. Create an Auto Scaling Group across at least two Availability Zones and attach the target group.
7. Configure target-tracking scaling based on average CPU utilization.
8. Point the simulator at the ALB DNS name.

Security groups: allow inbound TCP 80/443 to the ALB from intended clients; allow TCP 8080 to EC2 only from the ALB security group. Do not expose 8080 directly to the public internet. Prefer HTTPS on the ALB using an ACM certificate.

## Important design limitations

- This is a learning/portfolio implementation, not a production-ready high-throughput ingestion pipeline.
- It makes one S3 PutObject call per telemetry record, which can add latency and cost. A production design should batch records and/or use SQS/Kinesis/Kafka with retries and a dead-letter path.
- Local EBS files are instance-local. Auto Scaling replacements do not automatically share them, and terminating an instance may lose data on its root volume. Use AWS mode with S3 as the shared durable archive when running multiple instances; do not treat local JSONL files as fleet-wide storage.
- The endpoint currently archives synchronously. Under high load, use a durable queue and background consumers, add request authentication, rate limiting, idempotency, metrics, structured logs, and integration/load tests.
- The included `/health` is a simple ALB health endpoint. For production, consider a separate readiness check that verifies the app can serve traffic without making every health probe depend on S3.
