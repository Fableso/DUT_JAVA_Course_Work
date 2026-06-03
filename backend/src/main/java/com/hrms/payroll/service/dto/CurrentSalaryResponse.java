package com.hrms.payroll.service.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class CurrentSalaryResponse {

    private UUID employeeId;
    private BigDecimal currentAmount;
    private LocalDate currentEffectiveDate;
    private List<SalaryRecordResponse> history;
}
