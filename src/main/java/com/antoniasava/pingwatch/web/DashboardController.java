package com.antoniasava.pingwatch.web;

import com.antoniasava.pingwatch.check.CheckQueryService;
import com.antoniasava.pingwatch.check.CheckResult;
import com.antoniasava.pingwatch.check.MonitorStats;
import com.antoniasava.pingwatch.monitor.CreateMonitorRequest;
import com.antoniasava.pingwatch.monitor.MonitorResponse;
import com.antoniasava.pingwatch.monitor.MonitorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.Duration;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class DashboardController {

    private static final Duration STATS_WINDOW = Duration.ofHours(24);
    private static final int CHART_POINTS = 100;

    private final MonitorService monitorService;
    private final CheckQueryService checkQueryService;
    private final DateTimeFormatter dateTimeFormatter;
    private final DateTimeFormatter timeFormatter;

    public DashboardController(MonitorService monitorService,
                               CheckQueryService checkQueryService,
                               @Value("${pingwatch.timezone:Europe/Bucharest}") String timezone) {
        this.monitorService = monitorService;
        this.checkQueryService = checkQueryService;
        ZoneId zone = ZoneId.of(timezone);
        this.dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(zone);
        this.timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(zone);
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("monitors", monitorRows());
        model.addAttribute("form", new CreateMonitorRequest("", "", CreateMonitorRequest.DEFAULT_INTERVAL_SECONDS));
        return "dashboard";
    }

    @PostMapping("/monitors")
    public String create(@Valid @ModelAttribute("form") CreateMonitorRequest form,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new LinkedHashMap<>();
            bindingResult.getFieldErrors()
                    .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
            model.addAttribute("errors", errors);
            model.addAttribute("monitors", monitorRows());
            return "dashboard";
        }
        monitorService.create(form);
        return "redirect:/";
    }

    @PostMapping("/monitors/{id}/delete")
    public String delete(@PathVariable Long id) {
        monitorService.delete(id);
        return "redirect:/";
    }

    @GetMapping("/monitors/{id}")
    public String details(@PathVariable Long id, Model model) {
        MonitorResponse monitor = monitorService.findById(id);
        MonitorStats stats = checkQueryService.stats(id, STATS_WINDOW);
        List<CheckResult> recent = checkQueryService.recentChecks(id, CHART_POINTS);

        List<CheckResult> chronological = new ArrayList<>(recent);
        Collections.reverse(chronological);

        model.addAttribute("monitor", toRow(monitor, stats));
        model.addAttribute("checks", recent.stream().map(this::toCheckRow).toList());
        model.addAttribute("chartLabels", chronological.stream()
                .map(check -> timeFormatter.format(check.getCheckedAt()))
                .toList());
        model.addAttribute("chartValues", chronological.stream()
                .map(check -> check.isUp() ? Long.valueOf(check.getResponseTimeMs()) : null)
                .toList());
        return "monitor";
    }

    private List<MonitorRow> monitorRows() {
        return monitorService.findAll().stream()
                .map(monitor -> toRow(monitor, checkQueryService.stats(monitor.id(), STATS_WINDOW)))
                .toList();
    }

    private MonitorRow toRow(MonitorResponse monitor, MonitorStats stats) {
        return new MonitorRow(
                monitor.id(),
                monitor.name(),
                monitor.url(),
                monitor.intervalSeconds(),
                monitor.status().name(),
                formatPercent(stats.uptimePercent()),
                formatMillis(stats.averageResponseTimeMs()),
                monitor.lastCheckedAt() == null ? "Never" : dateTimeFormatter.format(monitor.lastCheckedAt())
        );
    }

    private CheckRow toCheckRow(CheckResult check) {
        return new CheckRow(
                dateTimeFormatter.format(check.getCheckedAt()),
                check.isUp(),
                check.getStatusCode() == null ? "-" : String.valueOf(check.getStatusCode()),
                check.getResponseTimeMs(),
                check.getErrorMessage() == null ? "" : check.getErrorMessage()
        );
    }

    private static String formatPercent(Double value) {
        return value == null ? "-" : String.format(Locale.ROOT, "%.1f%%", value);
    }

    private static String formatMillis(Double value) {
        return value == null ? "-" : Math.round(value) + " ms";
    }
}
