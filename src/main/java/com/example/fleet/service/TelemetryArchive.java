package com.example.fleet.service;

import com.example.fleet.model.TelemetryRecord;

public interface TelemetryArchive {
    void archive(TelemetryRecord record);
}
