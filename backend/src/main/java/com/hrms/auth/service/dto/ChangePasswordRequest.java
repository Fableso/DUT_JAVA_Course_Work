package com.hrms.auth.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Поточний пароль є обов'язковим")
        String currentPassword,

        @NotBlank(message = "Новий пароль є обов'язковим")
        @Size(min = 8, message = "Пароль повинен містити щонайменше 8 символів")
        @Pattern(regexp = ".*\\d.*", message = "Пароль повинен містити щонайменше одну цифру")
        String newPassword
) {}
