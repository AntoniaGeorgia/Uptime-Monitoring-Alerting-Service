package com.antoniasava.pingwatch.monitor;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class MonitorTest {

    private static final int THRESHOLD = 3;
    private final Instant now = Instant.parse("2026-01-01T10:00:00Z");

    @Test
    void isDueWhenNeverChecked() {
        Monitor monitor = new Monitor("Site", "https://site.test", 60);

        assertThat(monitor.isDue(now)).isTrue();
    }

    @Test
    void isDueOnlyAfterIntervalPassed() {
        Monitor monitor = new Monitor("Site", "https://site.test", 60);
        monitor.recordCheck(true, now, THRESHOLD);

        assertThat(monitor.isDue(now.plusSeconds(59))).isFalse();
        assertThat(monitor.isDue(now.plusSeconds(60))).isTrue();
    }

    @Test
    void goesDownAfterThresholdAndRecovers() {
        Monitor monitor = new Monitor("Site", "https://site.test", 60);
        monitor.recordCheck(true, now, THRESHOLD);

        assertThat(monitor.recordCheck(false, now, THRESHOLD)).isEqualTo(StatusChange.NONE);
        assertThat(monitor.recordCheck(false, now, THRESHOLD)).isEqualTo(StatusChange.NONE);
        assertThat(monitor.recordCheck(false, now, THRESHOLD)).isEqualTo(StatusChange.WENT_DOWN);
        assertThat(monitor.getStatus()).isEqualTo(MonitorStatus.DOWN);

        assertThat(monitor.recordCheck(false, now, THRESHOLD)).isEqualTo(StatusChange.NONE);

        assertThat(monitor.recordCheck(true, now, THRESHOLD)).isEqualTo(StatusChange.RECOVERED);
        assertThat(monitor.getStatus()).isEqualTo(MonitorStatus.UP);
        assertThat(monitor.getConsecutiveFailures()).isZero();
    }

    @Test
    void singleFailureDoesNotChangeStatus() {
        Monitor monitor = new Monitor("Site", "https://site.test", 60);
        monitor.recordCheck(true, now, THRESHOLD);

        monitor.recordCheck(false, now, THRESHOLD);

        assertThat(monitor.getStatus()).isEqualTo(MonitorStatus.UP);
        assertThat(monitor.getConsecutiveFailures()).isEqualTo(1);
    }
}
