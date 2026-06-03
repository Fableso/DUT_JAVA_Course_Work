package com.hrms.payroll.service.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PayrollRecordResponse(
        UUID id,
        UUID employeeId,
        String employeeNumber,
        String fullName,
        UUID departmentId,
        String departmentName,
        int vacationDays,
        int sickDays,
        BigDecimal grossAmount,
        BigDecimal incomeTax,
        BigDecimal militaryLevy,
        BigDecimal esvEmployer,
        BigDecimal netAmount
) {}
