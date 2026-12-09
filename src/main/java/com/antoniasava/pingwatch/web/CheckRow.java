package com.antoniasava.pingwatch.web;

public record CheckRow(
        String checkedAt,
        boolean up,
        String statusCode,
        long responseTimeMs,
        String error
) {
}
