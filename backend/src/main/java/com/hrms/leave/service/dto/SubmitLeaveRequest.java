package com.hrms.leave.service.dto;

import com.hrms.leave.domain.model.LeaveType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SubmitLeaveRequest(
        @NotNull LeaveType type,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {}
