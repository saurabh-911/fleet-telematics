package com.example.fleet.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fleet")
public class FleetProperties {
    private String logDirectory = "./logs";
    private double engineTemperatureThreshold = 105.0;
    private Aws aws = new Aws();

    public String getLogDirectory() { return logDirectory; }
    public void setLogDirectory(String logDirectory) { this.logDirectory = logDirectory; }
    public double getEngineTemperatureThreshold() { return engineTemperatureThreshold; }
    public void setEngineTemperatureThreshold(double value) { this.engineTemperatureThreshold = value; }
    public Aws getAws() { return aws; }
    public void setAws(Aws aws) { this.aws = aws; }

    public static class Aws {
        private boolean enabled = false;
        private String region = "ap-south-1";
        private String s3Bucket = "";
        private String eventBusName = "default";
        private String s3Prefix = "telemetry";

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getRegion() { return region; }
        public void setRegion(String region) { this.region = region; }
        public String getS3Bucket() { return s3Bucket; }
        public void setS3Bucket(String s3Bucket) { this.s3Bucket = s3Bucket; }
        public String getEventBusName() { return eventBusName; }
        public void setEventBusName(String eventBusName) { this.eventBusName = eventBusName; }
        public String getS3Prefix() { return s3Prefix; }
        public void setS3Prefix(String s3Prefix) { this.s3Prefix = s3Prefix; }
    }
}
