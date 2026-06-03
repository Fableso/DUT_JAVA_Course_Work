package com.hrms.performance.service.dto;

import java.util.UUID;

public record PerformanceReportEntry(
        UUID employeeId,
        String fullName,
        String departmentName,
        String positionName,
        Double weightedScore,
        String ratingStatus
) {}
