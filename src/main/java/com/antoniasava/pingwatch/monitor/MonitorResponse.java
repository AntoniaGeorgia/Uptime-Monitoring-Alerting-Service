package com.antoniasava.pingwatch.monitor;

import java.time.Instant;

public record MonitorResponse(
        Long id,
        String name,
        String url,
        int intervalSeconds,
        MonitorStatus status,
        Instant lastCheckedAt,
        Instant createdAt
) {

    public static MonitorResponse from(Monitor monitor) {
        return new MonitorResponse(
                monitor.getId(),
                monitor.getName(),
                monitor.getUrl(),
                monitor.getIntervalSeconds(),
                monitor.getStatus(),
                monitor.getLastCheckedAt(),
                monitor.getCreatedAt()
        );
    }
}
