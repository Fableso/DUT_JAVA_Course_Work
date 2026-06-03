package com.hrms.performance.service;

import com.hrms.performance.domain.model.CycleStatus;
import com.hrms.performance.domain.model.EmployeeMetric;
import com.hrms.performance.domain.model.MetricKeyResult;
import com.hrms.performance.exception.CycleCompletedException;
import com.hrms.performance.exception.CycleNotFoundException;
import com.hrms.performance.exception.MetricNotFoundException;
import com.hrms.performance.exception.WeightSumException;
import com.hrms.performance.repository.EmployeeMetricRepository;
import com.hrms.performance.repository.EvaluationCycleRepository;
import com.hrms.performance.repository.MetricKeyResultRepository;
import com.hrms.performance.service.dto.AssignMetricRequest;
import com.hrms.performance.service.dto.MetricResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class EmployeeMetricService {

    private final EmployeeMetricRepository metricRepository;
    private final MetricKeyResultRepository keyResultRepository;
    private final EvaluationCycleRepository cycleRepository;

    public MetricResponse assignMetric(AssignMetricRequest request) {
        var cycle = cycleRepository.findById(request.cycleId())
                .orElseThrow(() -> new CycleNotFoundException(request.cycleId()));
        if (cycle.getStatus() == CycleStatus.COMPLETED) {
            throw new CycleCompletedException(request.cycleId());
        }
        if (metricRepository.countByCycleIdAndEmployeeId(request.cycleId(), request.employeeId()) >= 10) {
            throw new IllegalStateException("Cannot assign more than 10 metrics per employee per cycle");
        }
        int existingWeight = metricRepository.findByCycleIdAndEmployeeId(request.cycleId(), request.employeeId())
                .stream().mapToInt(EmployeeMetric::getWeight).sum();
        if (existingWeight + request.weight() > 100) {
            throw new WeightSumException(existingWeight + request.weight());
        }

        EmployeeMetric metric = EmployeeMetric.builder()
                .cycleId(request.cycleId())
                .employeeId(request.employeeId())
                .name(request.name())
                .description(request.description())
                .weight(request.weight())
                .objective(request.objective())
                .build();
        metric = metricRepository.save(metric);

        List<MetricKeyResult> keyResults = saveKeyResults(metric.getId(), request.keyResults());
        return toResponse(metric, keyResults);
    }

    @Transactional(readOnly = true)
    public List<MetricResponse> getMetricsForEmployee(UUID employeeId, UUID cycleId) {
        return metricRepository.findByCycleIdAndEmployeeId(cycleId, employeeId).stream()
                .map(m -> toResponse(m, keyResultRepository.findByMetricId(m.getId())))
                .toList();
    }

    public MetricResponse updateMetric(UUID id, AssignMetricRequest request) {
        EmployeeMetric metric = metricRepository.findById(id)
                .orElseThrow(() -> new MetricNotFoundException(id));
        metric.setName(request.name());
        metric.setDescription(request.description());
        metric.setWeight(request.weight());
        metric.setObjective(request.objective());
        keyResultRepository.deleteByMetricId(id);
        List<MetricKeyResult> keyResults = saveKeyResults(id, request.keyResults());
        return toResponse(metricRepository.save(metric), keyResults);
    }

    public void deleteMetric(UUID id) {
        if (!metricRepository.existsById(id)) {
            throw new MetricNotFoundException(id);
        }
        metricRepository.deleteById(id);
    }

    private List<MetricKeyResult> saveKeyResults(UUID metricId, List<String> descriptions) {
        if (descriptions == null || descriptions.isEmpty()) {
            return List.of();
        }
        return keyResultRepository.saveAll(descriptions.stream()
                .map(d -> MetricKeyResult.builder().metricId(metricId).description(d).build())
                .toList());
    }

    private MetricResponse toResponse(EmployeeMetric m, List<MetricKeyResult> keyResults) {
        List<String> krs = keyResults.stream().map(MetricKeyResult::getDescription).toList();
        return new MetricResponse(m.getId(), m.getCycleId(), m.getEmployeeId(),
                m.getName(), m.getDescription(), m.getWeight(), m.getObjective(), krs, m.getCreatedAt());
    }
}
