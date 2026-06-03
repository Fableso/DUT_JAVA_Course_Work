package com.hrms.employee.service.dto;

import com.hrms.employee.domain.model.EmploymentType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class UpdateEmployeeRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String lastName;

    @Size(max = 100)
    private String middleName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private String gender;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "\\+380\\d{9}", message = "Phone format: +380XXXXXXXXX")
    private String phone;

    @Size(max = 500)
    private String address;

    @NotNull(message = "Department is required")
    private UUID departmentId;

    @NotNull(message = "Position is required")
    private UUID positionId;

    @NotNull(message = "Hire date is required")
    private LocalDate hireDate;

    @NotNull(message = "Employment type is required")
    private EmploymentType employmentType;
}
