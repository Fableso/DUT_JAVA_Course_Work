package com.hrms.leave.service.dto;

import jakarta.validation.constraints.NotBlank;

public record AdjustBalanceRequest(
        int delta,
        @NotBlank String reason
) {}
