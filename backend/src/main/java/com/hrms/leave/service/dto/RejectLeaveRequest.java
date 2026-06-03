package com.hrms.leave.service.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectLeaveRequest(
        @NotBlank String reason
) {}
