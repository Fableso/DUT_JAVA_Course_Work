package com.hrms.payroll.service.dto;

import com.hrms.payroll.domain.model.PayrollStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record CalculationSummaryResponse(
        UUID id,
        int year,
        int month,
        PayrollStatus status,
        UUID calculatedBy,
        LocalDateTime calculatedAt,
        int employeeCount,
        int skippedCount,
        BigDecimal totalGross,
        BigDecimal totalNet
) {}
