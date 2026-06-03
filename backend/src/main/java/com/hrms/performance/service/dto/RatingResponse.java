package com.hrms.performance.service.dto;

import com.hrms.performance.domain.model.RatingStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record RatingResponse(
        UUID id,
        UUID metricId,
        UUID employeeId,
        Integer score,
        String comment,
        RatingStatus status,
        UUID ratedByEmployeeId,
        String metricName,
        int weight,
        LocalDateTime updatedAt
) {}
