package com.hrms.leave.service.dto;

import java.util.UUID;

public record LeaveBalanceResponse(
        UUID employeeId,
        int year,
        int totalDays,
        int usedDays,
        int remainingDays
) {}
