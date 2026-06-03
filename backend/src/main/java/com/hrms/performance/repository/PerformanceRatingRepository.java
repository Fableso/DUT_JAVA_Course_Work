package com.hrms.performance.repository;

import com.hrms.performance.domain.model.PerformanceRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PerformanceRatingRepository extends JpaRepository<PerformanceRating, UUID> {

    Optional<PerformanceRating> findByMetricIdAndEmployeeId(UUID metricId, UUID employeeId);

    List<PerformanceRating> findByEmployeeId(UUID employeeId);

    List<PerformanceRating> findByMetricIdIn(List<UUID> metricIds);
}
