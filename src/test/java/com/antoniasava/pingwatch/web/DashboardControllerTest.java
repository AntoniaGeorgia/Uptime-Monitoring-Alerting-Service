package com.antoniasava.pingwatch.web;

import com.antoniasava.pingwatch.check.CheckQueryService;
import com.antoniasava.pingwatch.check.MonitorStats;
import com.antoniasava.pingwatch.monitor.MonitorResponse;
import com.antoniasava.pingwatch.monitor.MonitorService;
import com.antoniasava.pingwatch.monitor.MonitorStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MonitorService monitorService;

    @MockitoBean
    private CheckQueryService checkQueryService;

    @Test
    void dashboardShowsMonitorsWithStats() throws Exception {
        when(monitorService.findAll()).thenReturn(List.of(new MonitorResponse(
                1L, "Google", "https://www.google.com", 60, MonitorStatus.UP,
                Instant.parse("2026-01-01T10:00:00Z"), Instant.parse("2026-01-01T09:00:00Z"))));
        when(checkQueryService.stats(eq(1L), any())).thenReturn(new MonitorStats(24, 10, 9, 90.0, 123.4));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Google")))
                .andExpect(content().string(containsString("90.0%")))
                .andExpect(content().string(containsString("123 ms")));
    }

    @Test
    void validMonitorIsCreatedAndRedirects() throws Exception {
        mockMvc.perform(post("/monitors")
                        .param("name", "Google")
                        .param("url", "https://www.google.com")
                        .param("intervalSeconds", "60"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(monitorService).create(any());
    }

    @Test
    void invalidMonitorShowsErrors() throws Exception {
        when(monitorService.findAll()).thenReturn(List.of());

        mockMvc.perform(post("/monitors")
                        .param("name", "")
                        .param("url", "not-a-url")
                        .param("intervalSeconds", "60"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("must be a valid http or https URL")));

        verify(monitorService, never()).create(any());
    }
}
