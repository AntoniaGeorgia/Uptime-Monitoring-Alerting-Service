package com.antoniasava.pingwatch.check;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "pingwatch.checks.enabled", havingValue = "true", matchIfMissing = true)
public class CheckScheduler {

    private final CheckRunner runner;

    public CheckScheduler(CheckRunner runner) {
        this.runner = runner;
    }

    @Scheduled(
            initialDelayString = "${pingwatch.checks.initial-delay-ms:5000}",
            fixedDelayString = "${pingwatch.checks.poll-interval-ms:10000}"
    )
    public void run() {
        runner.runDueChecks();
    }
}
