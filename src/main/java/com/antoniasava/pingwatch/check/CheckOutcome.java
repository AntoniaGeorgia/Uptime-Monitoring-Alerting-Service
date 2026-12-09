package com.antoniasava.pingwatch.check;

public record CheckOutcome(boolean up, Integer statusCode, long responseTimeMs, String errorMessage) {
}
