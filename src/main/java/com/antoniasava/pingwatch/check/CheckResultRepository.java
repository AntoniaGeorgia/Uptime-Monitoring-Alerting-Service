package com.antoniasava.pingwatch.check;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface CheckResultRepository extends JpaRepository<CheckResult, Long> {

    List<CheckResult> findByMonitorIdOrderByCheckedAtDesc(Long monitorId, Pageable pageable);

    long countByMonitorIdAndCheckedAtAfter(Long monitorId, Instant since);

    long countByMonitorIdAndCheckedAtAfterAndUpTrue(Long monitorId, Instant since);

    @Query("""
            select avg(c.responseTimeMs) from CheckResult c
            where c.monitorId = :monitorId and c.checkedAt > :since and c.up = true
            """)
    Double averageResponseTimeSince(@Param("monitorId") Long monitorId, @Param("since") Instant since);
}
