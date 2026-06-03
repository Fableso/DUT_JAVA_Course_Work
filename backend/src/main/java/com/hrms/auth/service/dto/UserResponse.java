package com.hrms.auth.service.dto;

import com.hrms.auth.domain.model.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        Role role,
        boolean active,
        boolean mustChangePassword,
        LocalDateTime createdAt
) {}
