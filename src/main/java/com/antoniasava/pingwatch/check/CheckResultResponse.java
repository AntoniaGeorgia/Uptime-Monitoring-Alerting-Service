package com.antoniasava.pingwatch.check;

import java.time.Instant;

public record CheckResultResponse(
        Long id,
        Instant checkedAt,
        boolean up,
        Integer statusCode,
        long responseTimeMs,
        String errorMessage
) {

    public static CheckResultResponse from(CheckResult result) {
        return new CheckResultResponse(
                result.getId(),
                result.getCheckedAt(),
                result.isUp(),
                result.getStatusCode(),
                result.getResponseTimeMs(),
                result.getErrorMessage()
        );
    }
}
