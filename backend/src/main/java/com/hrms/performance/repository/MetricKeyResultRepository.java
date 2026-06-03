package com.hrms.performance.repository;

import com.hrms.performance.domain.model.MetricKeyResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MetricKeyResultRepository extends JpaRepository<MetricKeyResult, UUID> {

    List<MetricKeyResult> findByMetricId(UUID metricId);

    @Modifying
    @Query("DELETE FROM MetricKeyResult k WHERE k.metricId = :metricId")
    void deleteByMetricId(@Param("metricId") UUID metricId);
}
