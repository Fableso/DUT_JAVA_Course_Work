package com.hrms.auth.service.dto;

import com.hrms.auth.domain.model.Role;

import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserInfo user
) {
    public record UserInfo(
            UUID id,
            String email,
            Role role,
            boolean mustChangePassword
    ) {}
}
