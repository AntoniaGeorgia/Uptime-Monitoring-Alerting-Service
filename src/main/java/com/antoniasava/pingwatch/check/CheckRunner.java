package com.antoniasava.pingwatch.check;

import com.antoniasava.pingwatch.alert.AlertService;
import com.antoniasava.pingwatch.monitor.Monitor;
import com.antoniasava.pingwatch.monitor.MonitorRepository;
import com.antoniasava.pingwatch.monitor.StatusChange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
public class CheckRunner {

    private static final Logger log = LoggerFactory.getLogger(CheckRunner.class);

    private final MonitorRepository monitorRepository;
    private final UrlChecker urlChecker;
    private final CheckRecorder recorder;
    private final AlertService alertService;
    private final Clock clock;

    public CheckRunner(MonitorRepository monitorRepository,
                       UrlChecker urlChecker,
                       CheckRecorder recorder,
                       AlertService alertService,
                       Clock clock) {
        this.monitorRepository = monitorRepository;
        this.urlChecker = urlChecker;
        this.recorder = recorder;
        this.alertService = alertService;
        this.clock = clock;
    }

    public void runDueChecks() {
        Instant now = clock.instant();
        for (Monitor monitor : monitorRepository.findAll()) {
            if (monitor.isDue(now)) {
                try {
                    check(monitor);
                } catch (RuntimeException e) {
                    log.error("Check failed for monitor {}", monitor.getId(), e);
                }
            }
        }
    }

    private void check(Monitor monitor) {
        CheckOutcome outcome = urlChecker.check(monitor.getUrl());
        Instant checkedAt = clock.instant();
        log.debug("Checked {} -> up={} status={} time={}ms",
                monitor.getUrl(), outcome.up(), outcome.statusCode(), outcome.responseTimeMs());

        recorder.record(monitor.getId(), outcome, checkedAt).ifPresent(change -> {
            if (change == StatusChange.WENT_DOWN) {
                alertService.monitorDown(monitor, outcome, checkedAt);
            } else if (change == StatusChange.RECOVERED) {
                alertService.monitorRecovered(monitor, outcome, checkedAt);
            }
        });
    }
}
