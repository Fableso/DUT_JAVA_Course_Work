package com.hrms.performance.service;

import com.hrms.employee.domain.model.Employee;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.performance.domain.model.CycleStatus;
import com.hrms.performance.domain.model.EmployeeMetric;
import com.hrms.performance.domain.model.PerformanceRating;
import com.hrms.performance.domain.model.RatingStatus;
import com.hrms.performance.exception.CycleCompletedException;
import com.hrms.performance.exception.CycleNotFoundException;
import com.hrms.performance.exception.MetricNotFoundException;
import com.hrms.performance.repository.EmployeeMetricRepository;
import com.hrms.performance.repository.EvaluationCycleRepository;
import com.hrms.performance.repository.PerformanceRatingRepository;
import com.hrms.performance.service.dto.RateMetricRequest;
import com.hrms.performance.service.dto.RatingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class PerformanceRatingService {

    private final PerformanceRatingRepository ratingRepository;
    private final EmployeeMetricRepository metricRepository;
    private final EvaluationCycleRepository cycleRepository;
    private final EmployeeRepository employeeRepository;

    public RatingResponse saveRating(RateMetricRequest request, UUID raterUserId, boolean finalize) {
        Employee rater = employeeRepository.findByUserId(raterUserId)
                .orElseThrow(() -> new IllegalStateException("Employee not found for user"));
        EmployeeMetric metric = metricRepository.findById(request.metricId())
                .orElseThrow(() -> new MetricNotFoundException(request.metricId()));
        var cycle = cycleRepository.findById(metric.getCycleId())
                .orElseThrow(() -> new CycleNotFoundException(metric.getCycleId()));

        PerformanceRating rating = ratingRepository
                .findByMetricIdAndEmployeeId(request.metricId(), metric.getEmployeeId())
                .orElse(PerformanceRating.builder()
                        .metricId(request.metricId())
                        .employeeId(metric.getEmployeeId())
                        .build());

        if (rating.getStatus() == RatingStatus.FINALIZED && cycle.getStatus() == CycleStatus.COMPLETED) {
            throw new CycleCompletedException(cycle.getId());
        }
        if (finalize && cycle.getStatus() == CycleStatus.COMPLETED) {
            throw new CycleCompletedException(cycle.getId());
        }

        rating.setScore(request.score());
        rating.setComment(request.comment());
        rating.setRatedByEmployeeId(rater.getId());
        if (finalize) {
            rating.setStatus(RatingStatus.FINALIZED);
        }

        return toResponse(ratingRepository.save(rating), metric);
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsForEmployee(UUID employeeId) {
        return ratingRepository.findByEmployeeId(employeeId).stream()
                .map(r -> toResponse(r, metricRepository.findById(r.getMetricId()).orElse(null)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RatingResponse> getMyFinalizedRatings(UUID userId) {
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("Employee not found for user"));
        return ratingRepository.findByEmployeeId(employee.getId()).stream()
                .filter(r -> r.getStatus() == RatingStatus.FINALIZED)
                .map(r -> toResponse(r, metricRepository.findById(r.getMetricId()).orElse(null)))
                .toList();
    }

    private RatingResponse toResponse(PerformanceRating r, EmployeeMetric metric) {
        String metricName = metric != null ? metric.getName() : null;
        int weight = metric != null ? metric.getWeight() : 0;
        return new RatingResponse(r.getId(), r.getMetricId(), r.getEmployeeId(),
                r.getScore(), r.getComment(), r.getStatus(), r.getRatedByEmployeeId(),
                metricName, weight, r.getUpdatedAt());
    }
}
