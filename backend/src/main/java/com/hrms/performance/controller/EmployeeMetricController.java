package com.hrms.performance.controller;

import com.hrms.performance.service.EmployeeMetricService;
import com.hrms.performance.service.dto.AssignMetricRequest;
import com.hrms.performance.service.dto.MetricResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/performance/metrics")
@RequiredArgsConstructor
@Tag(name = "Performance - Metrics", description = "Employee metric management")
public class EmployeeMetricController {

    private final EmployeeMetricService metricService;

    @Operation(summary = "Assign a metric to an employee")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Metric assigned"),
            @ApiResponse(responseCode = "400", description = "Weight sum exceeds 100 or max metrics reached"),
            @ApiResponse(responseCode = "422", description = "Cycle is completed")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public MetricResponse assign(@Valid @RequestBody AssignMetricRequest request) {
        return metricService.assignMetric(request);
    }

    @Operation(summary = "Get metrics for an employee in a cycle")
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public List<MetricResponse> getForEmployee(@PathVariable UUID employeeId,
                                               @RequestParam UUID cycleId) {
        return metricService.getMetricsForEmployee(employeeId, cycleId);
    }

    @Operation(summary = "Update a metric")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public MetricResponse update(@PathVariable UUID id, @Valid @RequestBody AssignMetricRequest request) {
        return metricService.updateMetric(id, request);
    }

    @Operation(summary = "Delete a metric")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public void delete(@PathVariable UUID id) {
        metricService.deleteMetric(id);
    }
}
