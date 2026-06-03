package com.hrms.performance.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RateMetricRequest(
        @NotNull UUID metricId,
        @Min(1) @Max(5) int score,
        String comment
) {}
