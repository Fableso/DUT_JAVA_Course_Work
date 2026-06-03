package com.hrms.performance.service.dto;

import java.util.List;

public record PerformanceReportResponse(
        List<PerformanceReportEntry> entries,
        Double departmentAverage,
        Double companyAverage
) {}
