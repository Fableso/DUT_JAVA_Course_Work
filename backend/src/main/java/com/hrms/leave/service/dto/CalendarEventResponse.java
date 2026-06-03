package com.hrms.leave.service.dto;

import com.hrms.leave.domain.model.LeaveType;

import java.time.LocalDate;
import java.util.UUID;

public record CalendarEventResponse(
        UUID employeeId,
        String fullName,
        LeaveType type,
        LocalDate startDate,
        LocalDate endDate
) {}
