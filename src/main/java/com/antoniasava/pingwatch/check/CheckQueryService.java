package com.antoniasava.pingwatch.check;

import com.antoniasava.pingwatch.monitor.MonitorNotFoundException;
import com.antoniasava.pingwatch.monitor.MonitorRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CheckQueryService {

    public static final int MAX_LIMIT = 500;

    private final MonitorRepository monitorRepository;
    private final CheckResultRepository checkResultRepository;
    private final Clock clock;

    public CheckQueryService(MonitorRepository monitorRepository,
                             CheckResultRepository checkResultRepository,
                             Clock clock) {
        this.monitorRepository = monitorRepository;
        this.checkResultRepository = checkResultRepository;
        this.clock = clock;
    }

    public List<CheckResult> recentChecks(Long monitorId, int limit) {
        requireMonitor(monitorId);
        int safeLimit = Math.max(1, Math.min(limit, MAX_LIMIT));
        return checkResultRepository.findByMonitorIdOrderByCheckedAtDesc(monitorId, PageRequest.of(0, safeLimit));
    }

    public MonitorStats stats(Long monitorId, Duration window) {
        requireMonitor(monitorId);
        Instant since = clock.instant().minus(window);
        long total = checkResultRepository.countByMonitorIdAndCheckedAtAfter(monitorId, since);
        long up = checkResultRepository.countByMonitorIdAndCheckedAtAfterAndUpTrue(monitorId, since);
        Double average = checkResultRepository.averageResponseTimeSince(monitorId, since);
        Double uptime = total == 0 ? null : up * 100.0 / total;
        return new MonitorStats(window.toHours(), total, up, uptime, average);
    }

    private void requireMonitor(Long monitorId) {
        if (!monitorRepository.existsById(monitorId)) {
            throw new MonitorNotFoundException(monitorId);
        }
    }
}
