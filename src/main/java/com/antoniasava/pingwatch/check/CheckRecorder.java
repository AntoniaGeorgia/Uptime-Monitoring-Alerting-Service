package com.antoniasava.pingwatch.check;

import com.antoniasava.pingwatch.monitor.MonitorRepository;
import com.antoniasava.pingwatch.monitor.StatusChange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class CheckRecorder {

    private final MonitorRepository monitorRepository;
    private final CheckResultRepository checkResultRepository;
    private final int failureThreshold;

    public CheckRecorder(MonitorRepository monitorRepository,
                         CheckResultRepository checkResultRepository,
                         @Value("${pingwatch.checks.failure-threshold:3}") int failureThreshold) {
        this.monitorRepository = monitorRepository;
        this.checkResultRepository = checkResultRepository;
        this.failureThreshold = failureThreshold;
    }

    @Transactional
    public Optional<StatusChange> record(Long monitorId, CheckOutcome outcome, Instant checkedAt) {
        return monitorRepository.findById(monitorId).map(monitor -> {
            checkResultRepository.save(new CheckResult(monitorId, checkedAt, outcome));
            return monitor.recordCheck(outcome.up(), checkedAt, failureThreshold);
        });
    }
}
