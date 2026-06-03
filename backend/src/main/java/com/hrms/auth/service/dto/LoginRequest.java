package com.hrms.auth.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email є обов'язковим полем")
        @Email(message = "Введіть коректний email")
        String email,

        @NotBlank(message = "Пароль є обов'язковим полем")
        String password
) {}
