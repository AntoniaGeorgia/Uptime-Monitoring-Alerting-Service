package com.antoniasava.pingwatch.monitor;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MonitorService {

    private final MonitorRepository repository;

    public MonitorService(MonitorRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MonitorResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(MonitorResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public MonitorResponse findById(Long id) {
        return repository.findById(id)
                .map(MonitorResponse::from)
                .orElseThrow(() -> new MonitorNotFoundException(id));
    }

    @Transactional
    public MonitorResponse create(CreateMonitorRequest request) {
        Monitor monitor = new Monitor(request.name().trim(), request.url().trim(), request.intervalOrDefault());
        return MonitorResponse.from(repository.save(monitor));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new MonitorNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
