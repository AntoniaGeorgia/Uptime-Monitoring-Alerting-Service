package com.antoniasava.pingwatch.check;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/monitors/{monitorId}")
public class CheckController {

    private static final int MAX_HOURS = 720;

    private final CheckQueryService checkQueryService;

    public CheckController(CheckQueryService checkQueryService) {
        this.checkQueryService = checkQueryService;
    }

    @GetMapping("/checks")
    public List<CheckResultResponse> checks(@PathVariable Long monitorId,
                                            @RequestParam(defaultValue = "50") int limit) {
        return checkQueryService.recentChecks(monitorId, limit).stream()
                .map(CheckResultResponse::from)
                .toList();
    }

    @GetMapping("/stats")
    public MonitorStats stats(@PathVariable Long monitorId,
                              @RequestParam(defaultValue = "24") int hours) {
        int safeHours = Math.max(1, Math.min(hours, MAX_HOURS));
        return checkQueryService.stats(monitorId, Duration.ofHours(safeHours));
    }
}
