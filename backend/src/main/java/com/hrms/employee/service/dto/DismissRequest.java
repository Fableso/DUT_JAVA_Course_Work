package com.hrms.employee.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class DismissRequest {

    @NotNull(message = "Дата звільнення є обов'язковою")
    private LocalDate dismissalDate;

    @NotBlank(message = "Причина звільнення є обов'язковою")
    @Size(min = 5, message = "Причина звільнення має містити щонайменше 5 символів")
    private String reason;
}
