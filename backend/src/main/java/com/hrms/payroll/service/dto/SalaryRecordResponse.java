package com.hrms.payroll.service.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class SalaryRecordResponse {

    private UUID id;
    private BigDecimal amount;
    private LocalDate effectiveDate;
    private String changedByEmail;
    private LocalDateTime createdAt;
}
