package com.hrms.leave.service.dto;

import com.hrms.leave.domain.model.LeaveStatus;
import com.hrms.leave.domain.model.LeaveType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LeaveRequestResponse(
        UUID id,
        UUID employeeId,
        String employeeFullName,
        String departmentName,
        LeaveType type,
        LocalDate startDate,
        LocalDate endDate,
        int daysCount,
        LeaveStatus status,
        String rejectionReason,
        LocalDateTime createdAt
) {}
