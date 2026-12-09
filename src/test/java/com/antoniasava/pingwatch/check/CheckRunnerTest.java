package com.antoniasava.pingwatch.check;

import com.antoniasava.pingwatch.alert.AlertService;
import com.antoniasava.pingwatch.monitor.Monitor;
import com.antoniasava.pingwatch.monitor.MonitorRepository;
import com.antoniasava.pingwatch.monitor.StatusChange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckRunnerTest {

    @Mock
    private MonitorRepository monitorRepository;

    @Mock
    private UrlChecker urlChecker;

    @Mock
    private CheckRecorder recorder;

    @Mock
    private AlertService alertService;

    private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
    private CheckRunner runner;

    @BeforeEach
    void setUp() {
        runner = new CheckRunner(monitorRepository, urlChecker, recorder, alertService, clock);
    }

    @Test
    void sendsAlertWhenMonitorGoesDown() {
        Monitor monitor = new Monitor("Site", "https://site.test", 60);
        CheckOutcome outcome = new CheckOutcome(false, 500, 120, "HTTP 500");
        when(monitorRepository.findAll()).thenReturn(List.of(monitor));
        when(urlChecker.check("https://site.test")).thenReturn(outcome);
        when(recorder.record(any(), eq(outcome), any())).thenReturn(Optional.of(StatusChange.WENT_DOWN));

        runner.runDueChecks();

        verify(alertService).monitorDown(eq(monitor), eq(outcome), any());
        verify(alertService, never()).monitorRecovered(any(), any(), any());
    }

    @Test
    void sendsAlertWhenMonitorRecovers() {
        Monitor monitor = new Monitor("Site", "https://site.test", 60);
        CheckOutcome outcome = new CheckOutcome(true, 200, 80, null);
        when(monitorRepository.findAll()).thenReturn(List.of(monitor));
        when(urlChecker.check("https://site.test")).thenReturn(outcome);
        when(recorder.record(any(), eq(outcome), any())).thenReturn(Optional.of(StatusChange.RECOVERED));

        runner.runDueChecks();

        verify(alertService).monitorRecovered(eq(monitor), eq(outcome), any());
    }

    @Test
    void doesNotAlertWhenStatusIsUnchanged() {
        Monitor monitor = new Monitor("Site", "https://site.test", 60);
        CheckOutcome outcome = new CheckOutcome(true, 200, 80, null);
        when(monitorRepository.findAll()).thenReturn(List.of(monitor));
        when(urlChecker.check("https://site.test")).thenReturn(outcome);
        when(recorder.record(any(), eq(outcome), any())).thenReturn(Optional.of(StatusChange.NONE));

        runner.runDueChecks();

        verifyNoInteractions(alertService);
    }

    @Test
    void skipsMonitorsThatAreNotDue() {
        Monitor monitor = new Monitor("Site", "https://site.test", 60);
        monitor.recordCheck(true, clock.instant(), 3);
        when(monitorRepository.findAll()).thenReturn(List.of(monitor));

        runner.runDueChecks();

        verifyNoInteractions(urlChecker, recorder, alertService);
    }
}
