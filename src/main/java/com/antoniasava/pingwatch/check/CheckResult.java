package com.antoniasava.pingwatch.check;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "check_results")
public class CheckResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "monitor_id", nullable = false)
    private Long monitorId;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt;

    @Column(nullable = false)
    private boolean up;

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "response_time_ms", nullable = false)
    private long responseTimeMs;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    protected CheckResult() {
    }

    public CheckResult(Long monitorId, Instant checkedAt, CheckOutcome outcome) {
        this.monitorId = monitorId;
        this.checkedAt = checkedAt;
        this.up = outcome.up();
        this.statusCode = outcome.statusCode();
        this.responseTimeMs = outcome.responseTimeMs();
        this.errorMessage = outcome.errorMessage();
    }

    public Long getId() {
        return id;
    }

    public Long getMonitorId() {
        return monitorId;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }

    public boolean isUp() {
        return up;
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
