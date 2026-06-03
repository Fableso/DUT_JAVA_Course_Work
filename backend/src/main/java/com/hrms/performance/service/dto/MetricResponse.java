package com.hrms.performance.service.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record MetricResponse(
        UUID id,
        UUID cycleId,
        UUID employeeId,
        String name,
        String description,
        int weight,
        String objective,
        List<String> keyResults,
        LocalDateTime createdAt
) {}
