package com.hrms.performance.controller;

import com.hrms.performance.service.PerformanceReportService;
import com.hrms.performance.service.dto.PerformanceReportResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/performance/report")
@RequiredArgsConstructor
@Tag(name = "Performance - Report", description = "Performance reporting")
public class PerformanceReportController {

    private final PerformanceReportService reportService;

    @Operation(summary = "Get performance report for a cycle")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public PerformanceReportResponse getReport(@RequestParam UUID cycleId,
                                               @RequestParam(required = false) UUID departmentId) {
        return reportService.getReport(cycleId, departmentId);
    }
}
