package com.hrms.auth.service.dto;

import com.hrms.auth.domain.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Email є обов'язковим")
        @Email(message = "Введіть коректний email")
        String email,

        @NotBlank(message = "Пароль є обов'язковим")
        @Size(min = 8, message = "Пароль повинен містити щонайменше 8 символів")
        String temporaryPassword,

        @NotNull(message = "Роль є обов'язковою")
        Role role
) {}
