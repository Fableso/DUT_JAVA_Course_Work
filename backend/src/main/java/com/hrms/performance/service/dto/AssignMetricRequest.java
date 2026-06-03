package com.hrms.performance.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record AssignMetricRequest(
        @NotNull UUID cycleId,
        @NotNull UUID employeeId,
        @NotBlank String name,
        String description,
        @Min(1) @Max(100) int weight,
        String objective,
        List<String> keyResults
) {}
