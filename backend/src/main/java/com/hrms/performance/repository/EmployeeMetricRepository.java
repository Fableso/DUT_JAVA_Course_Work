package com.hrms.performance.repository;

import com.hrms.performance.domain.model.EmployeeMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeMetricRepository extends JpaRepository<EmployeeMetric, UUID> {

    List<EmployeeMetric> findByCycleIdAndEmployeeId(UUID cycleId, UUID employeeId);

    List<EmployeeMetric> findByCycleId(UUID cycleId);

    int countByCycleIdAndEmployeeId(UUID cycleId, UUID employeeId);
}
