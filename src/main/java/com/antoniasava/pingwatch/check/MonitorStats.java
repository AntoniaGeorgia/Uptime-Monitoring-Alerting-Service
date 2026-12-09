package com.antoniasava.pingwatch.check;

public record MonitorStats(
        long windowHours,
        long totalChecks,
        long upChecks,
        Double uptimePercent,
        Double averageResponseTimeMs
) {
}
