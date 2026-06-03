package com.hrms.employee.service.dto;

import com.hrms.employee.domain.model.EmploymentType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateEmployeeRequest {

    @NotBlank(message = "Ім'я обов'язкове")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Прізвище обов'язкове")
    @Size(max = 100)
    private String lastName;

    @Size(max = 100)
    private String middleName;

    @NotNull(message = "Дата народження обов'язкова")
    @Past(message = "Дата народження повинна бути у минулому")
    private LocalDate dateOfBirth;

    private String gender;

    @NotBlank(message = "Email обов'язковий")
    @Email(message = "Введіть коректний email")
    private String email;

    @NotBlank(message = "Телефон обов'язковий")
    @Pattern(regexp = "\\+380\\d{9}", message = "Введіть номер у форматі +380XXXXXXXXX")
    private String phone;

    private String address;

    @NotBlank(message = "ІПН обов'язковий")
    @Pattern(regexp = "\\d{10}", message = "ІПН має містити рівно 10 цифр")
    private String taxId;

    @NotBlank(message = "Серія та номер паспорту обов'язкові")
    @Size(max = 20)
    private String passportNumber;

    @NotNull(message = "Відділ обов'язковий")
    private UUID departmentId;

    @NotNull(message = "Посада обов'язкова")
    private UUID positionId;

    @NotNull(message = "Дата прийому обов'язкова")
    private LocalDate hireDate;

    @NotNull(message = "Тип зайнятості обов'язковий")
    private EmploymentType employmentType;

    @DecimalMin(value = "0.0", inclusive = false, message = "Зарплата повинна бути більше 0")
    private BigDecimal salary;
}
