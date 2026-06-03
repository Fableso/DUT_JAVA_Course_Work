package com.hrms.performance.service.dto;

import com.hrms.performance.domain.model.CycleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateCycleRequest(
        @NotBlank String name,
        @NotNull CycleType type,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {}
