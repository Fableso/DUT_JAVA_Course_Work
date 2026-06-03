package com.hrms.performance.service.dto;

import com.hrms.performance.domain.model.CycleStatus;
import com.hrms.performance.domain.model.CycleType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record CycleResponse(
        UUID id,
        String name,
        CycleType type,
        LocalDate startDate,
        LocalDate endDate,
        CycleStatus status,
        LocalDateTime createdAt
) {}
