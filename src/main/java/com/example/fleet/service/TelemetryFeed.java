package com.example.fleet.service;

import com.example.fleet.model.TelemetryRecord;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

@Component
public class TelemetryFeed {
    private static final int MAX_RECORDS = 500;

    private final ConcurrentLinkedDeque<TelemetryRecord> records = new ConcurrentLinkedDeque<>();

    public void add(TelemetryRecord record) {
        records.addFirst(record);
        while (records.size() > MAX_RECORDS) {
            records.pollLast();
        }
    }

    public List<TelemetryRecord> recent(int limit) {
        return new ArrayList<>(records.stream().limit(limit).toList());
    }
}