# AWS EC2 Deployment

## Prerequisites

- An EC2 instance or launch template using Java 25.
- An IAM instance profile with least-privilege permissions for the selected S3 bucket/prefix and EventBridge bus.
- A security group that does not expose port 8080 publicly.
- An S3 bucket and EventBridge/SNS resources if AWS mode is enabled.

Example application permissions:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Action": "s3:PutObject",
      "Resource": "arn:aws:s3:::YOUR_BUCKET/telemetry/*"
    },
    {
      "Effect": "Allow",
      "Action": "events:PutEvents",
      "Resource": "arn:aws:events:REGION:ACCOUNT_ID:event-bus/EVENT_BUS_NAME"
    }
  ]
}
```

Add only the permissions required for Session Manager separately if that is the access method. Never put AWS access keys in the unit file, repository, or `.env` committed to source control.

## Install and run

```bash
mvn clean package
scp target/fleet-telematics-0.0.1-SNAPSHOT.jar ec2-user@HOST:/opt/fleet/
```

On the instance, create `/etc/fleet-telematics.env` with ownership and permissions restricted to the service account:

```text
SERVER_PORT=8080
FLEET_AWS_ENABLED=true
AWS_REGION=ap-south-1
FLEET_AWS_S3_BUCKET=YOUR_BUCKET
FLEET_AWS_S3_PREFIX=telemetry
FLEET_EVENT_BUS_NAME=default
```

Create `/etc/systemd/system/fleet-telematics.service`:

```ini
[Unit]
Description=Fleet Telematics API
After=network-online.target
Wants=network-online.target

[Service]
User=fleet
WorkingDirectory=/opt/fleet
EnvironmentFile=/etc/fleet-telematics.env
ExecStart=/usr/bin/java -jar /opt/fleet/fleet-telematics-0.0.1-SNAPSHOT.jar
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
```

Then run:

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now fleet-telematics
curl -i http://127.0.0.1:8080/health
sudo journalctl -u fleet-telematics -f
```

For an ALB, allow EC2 port 8080 only from the ALB security group and use `/health` for the target health check. Allow public HTTP/HTTPS only at the ALB, preferably terminating HTTPS with an ACM certificate. An Auto Scaling Group requires a launch template and S3 mode for shared durable archival; local EBS logs remain isolated per instance.

## EventBridge to SNS

Create or select an SNS topic, subscribe and confirm the destination, then create an EventBridge rule matching `source = com.fleet.telemetry` and `detail-type = VehicleEmergencyAlert`. Add the SNS topic as a target and verify the EventBridge-to-SNS resource policy. The application only publishes the EventBridge event; it cannot confirm final email or SMS delivery.
