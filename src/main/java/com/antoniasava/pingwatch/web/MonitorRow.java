package com.antoniasava.pingwatch.web;

public record MonitorRow(
        Long id,
        String name,
        String url,
        int intervalSeconds,
        String status,
        String uptime,
        String averageResponse,
        String lastChecked
) {
}
