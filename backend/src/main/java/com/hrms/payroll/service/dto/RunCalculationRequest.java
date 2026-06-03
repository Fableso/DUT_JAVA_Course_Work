package com.hrms.payroll.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record RunCalculationRequest(
        @Min(1900) @Max(2200) int year,
        @Min(1) @Max(12) int month
) {}
