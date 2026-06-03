package com.hrms.performance.service;

import com.hrms.employee.repository.DepartmentRepository;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.employee.repository.PositionRepository;
import com.hrms.performance.domain.model.EmployeeMetric;
import com.hrms.performance.domain.model.PerformanceRating;
import com.hrms.performance.domain.model.RatingStatus;
import com.hrms.performance.repository.EmployeeMetricRepository;
import com.hrms.performance.repository.PerformanceRatingRepository;
import com.hrms.performance.service.dto.PerformanceReportEntry;
import com.hrms.performance.service.dto.PerformanceReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PerformanceReportService {

    private final EmployeeMetricRepository metricRepository;
    private final PerformanceRatingRepository ratingRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;

    public PerformanceReportResponse getReport(UUID cycleId, UUID departmentId) {
        List<EmployeeMetric> allMetrics = metricRepository.findByCycleId(cycleId);
        Map<UUID, List<EmployeeMetric>> metricsByEmployee = allMetrics.stream()
                .collect(Collectors.groupingBy(EmployeeMetric::getEmployeeId));

        List<com.hrms.employee.domain.model.Employee> employees;
        if (departmentId != null) {
            employees = employeeRepository.findByDepartmentIdAndActiveTrue(departmentId);
        } else {
            employees = employeeRepository.findAllById(metricsByEmployee.keySet());
        }

        List<PerformanceReportEntry> entries = new ArrayList<>();
        for (var emp : employees) {
            List<EmployeeMetric> metrics = metricsByEmployee.getOrDefault(emp.getId(), List.of());
            if (metrics.isEmpty()) continue;

            List<UUID> metricIds = metrics.stream().map(EmployeeMetric::getId).toList();
            List<PerformanceRating> ratings = ratingRepository.findByMetricIdIn(metricIds);
            Map<UUID, PerformanceRating> ratingByMetric = ratings.stream()
                    .collect(Collectors.toMap(PerformanceRating::getMetricId, r -> r, (a, b) -> a));

            boolean hasFinalized = ratings.stream().anyMatch(r -> r.getStatus() == RatingStatus.FINALIZED);
            boolean hasDraft = ratings.stream().anyMatch(r -> r.getStatus() == RatingStatus.DRAFT);

            Double weightedScore = null;
            String ratingStatusStr = "NOT_RATED";

            if (hasFinalized) {
                double scoreSum = 0;
                int weightSum = 0;
                for (EmployeeMetric m : metrics) {
                    PerformanceRating r = ratingByMetric.get(m.getId());
                    if (r != null && r.getStatus() == RatingStatus.FINALIZED && r.getScore() != null) {
                        scoreSum += (double) r.getScore() * m.getWeight();
                        weightSum += m.getWeight();
                    }
                }
                if (weightSum > 0) {
                    weightedScore = scoreSum / weightSum * 20.0;
                }
                ratingStatusStr = "FINALIZED";
            } else if (hasDraft) {
                ratingStatusStr = "DRAFT";
            }

            String deptName = departmentRepository.findById(emp.getDepartmentId())
                    .map(d -> d.getName()).orElse("");
            String posName = positionRepository.findById(emp.getPositionId())
                    .map(p -> p.getTitle()).orElse("");

            entries.add(new PerformanceReportEntry(emp.getId(),
                    emp.getFirstName() + " " + emp.getLastName(),
                    deptName, posName, weightedScore, ratingStatusStr));
        }

        DoubleSummaryStatistics companyStats = entries.stream()
                .filter(e -> e.weightedScore() != null)
                .mapToDouble(PerformanceReportEntry::weightedScore)
                .summaryStatistics();

        Double companyAverage = companyStats.getCount() > 0 ? companyStats.getAverage() : null;

        Double deptAverage = null;
        if (departmentId != null) {
            deptAverage = companyAverage;
        }

        return new PerformanceReportResponse(entries, deptAverage, companyAverage);
    }
}
