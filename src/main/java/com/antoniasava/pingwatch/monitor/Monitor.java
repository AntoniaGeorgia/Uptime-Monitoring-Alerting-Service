package com.antoniasava.pingwatch.monitor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "monitors")
public class Monitor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(name = "interval_seconds", nullable = false)
    private int intervalSeconds;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MonitorStatus status = MonitorStatus.UNKNOWN;

    @Column(name = "consecutive_failures", nullable = false)
    private int consecutiveFailures;

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Monitor() {
    }

    public Monitor(String name, String url, int intervalSeconds) {
        this.name = name;
        this.url = url;
        this.intervalSeconds = intervalSeconds;
    }

    public boolean isDue(Instant now) {
        return lastCheckedAt == null || !now.isBefore(lastCheckedAt.plusSeconds(intervalSeconds));
    }

    public StatusChange recordCheck(boolean up, Instant checkedAt, int failureThreshold) {
        lastCheckedAt = checkedAt;

        if (up) {
            MonitorStatus previous = status;
            consecutiveFailures = 0;
            status = MonitorStatus.UP;
            return previous == MonitorStatus.DOWN ? StatusChange.RECOVERED : StatusChange.NONE;
        }

        consecutiveFailures++;
        if (consecutiveFailures >= failureThreshold && status != MonitorStatus.DOWN) {
            status = MonitorStatus.DOWN;
            return StatusChange.WENT_DOWN;
        }
        return StatusChange.NONE;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public int getIntervalSeconds() {
        return intervalSeconds;
    }

    public MonitorStatus getStatus() {
        return status;
    }

    public int getConsecutiveFailures() {
        return consecutiveFailures;
    }

    public Instant getLastCheckedAt() {
        return lastCheckedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
