package com.antoniasava.pingwatch.monitor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MonitorServiceTest {

    @Mock
    private MonitorRepository repository;

    @InjectMocks
    private MonitorService service;

    @Test
    void createUsesDefaultIntervalWhenMissing() {
        when(repository.save(any(Monitor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MonitorResponse response = service.create(new CreateMonitorRequest(" Google ", "https://www.google.com", null));

        ArgumentCaptor<Monitor> saved = ArgumentCaptor.forClass(Monitor.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Google");
        assertThat(saved.getValue().getIntervalSeconds()).isEqualTo(CreateMonitorRequest.DEFAULT_INTERVAL_SECONDS);
        assertThat(response.url()).isEqualTo("https://www.google.com");
    }

    @Test
    void findByIdThrowsWhenMonitorDoesNotExist() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(42L))
                .isInstanceOf(MonitorNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void deleteThrowsWhenMonitorDoesNotExist() {
        when(repository.existsById(7L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(7L)).isInstanceOf(MonitorNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }
}
