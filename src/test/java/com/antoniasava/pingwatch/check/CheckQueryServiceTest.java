package com.antoniasava.pingwatch.check;

import com.antoniasava.pingwatch.monitor.MonitorNotFoundException;
import com.antoniasava.pingwatch.monitor.MonitorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckQueryServiceTest {

    @Mock
    private MonitorRepository monitorRepository;

    @Mock
    private CheckResultRepository checkResultRepository;

    private final Instant now = Instant.parse("2026-01-02T10:00:00Z");
    private CheckQueryService service;

    @BeforeEach
    void setUp() {
        service = new CheckQueryService(monitorRepository, checkResultRepository, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void calculatesUptimePercentage() {
        Instant since = now.minus(Duration.ofHours(24));
        when(monitorRepository.existsById(1L)).thenReturn(true);
        when(checkResultRepository.countByMonitorIdAndCheckedAtAfter(1L, since)).thenReturn(200L);
        when(checkResultRepository.countByMonitorIdAndCheckedAtAfterAndUpTrue(1L, since)).thenReturn(150L);
        when(checkResultRepository.averageResponseTimeSince(1L, since)).thenReturn(240.5);

        MonitorStats stats = service.stats(1L, Duration.ofHours(24));

        assertThat(stats.totalChecks()).isEqualTo(200);
        assertThat(stats.uptimePercent()).isEqualTo(75.0);
        assertThat(stats.averageResponseTimeMs()).isEqualTo(240.5);
    }

    @Test
    void uptimeIsNullWithoutChecks() {
        when(monitorRepository.existsById(1L)).thenReturn(true);

        MonitorStats stats = service.stats(1L, Duration.ofHours(24));

        assertThat(stats.totalChecks()).isZero();
        assertThat(stats.uptimePercent()).isNull();
    }

    @Test
    void throwsWhenMonitorDoesNotExist() {
        when(monitorRepository.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> service.stats(9L, Duration.ofHours(24)))
                .isInstanceOf(MonitorNotFoundException.class);
    }
}
