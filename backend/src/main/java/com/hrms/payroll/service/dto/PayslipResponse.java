package com.hrms.payroll.service.dto;

import com.hrms.payroll.domain.model.PayrollStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record PayslipResponse(
        UUID recordId,
        UUID calculationId,
        int year,
        int month,
        PayrollStatus calculationStatus,
        String employeeNumber,
        String fullName,
        String departmentName,
        int vacationDays,
        int sickDays,
        BigDecimal grossAmount,
        BigDecimal incomeTax,
        BigDecimal militaryLevy,
        BigDecimal esvEmployer,
        BigDecimal netAmount
) {}
