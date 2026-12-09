package com.antoniasava.pingwatch.monitor;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CreateMonitorRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 2048) @URL(regexp = "^https?://.*", message = "must be a valid http or https URL") String url,
        @Min(30) @Max(3600) Integer intervalSeconds
) {
    public static final int DEFAULT_INTERVAL_SECONDS = 60;

    public int intervalOrDefault() {
        return intervalSeconds != null ? intervalSeconds : DEFAULT_INTERVAL_SECONDS;
    }
}
