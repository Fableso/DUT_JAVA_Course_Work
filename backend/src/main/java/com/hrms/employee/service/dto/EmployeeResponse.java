package com.hrms.employee.service.dto;

import com.hrms.employee.domain.model.EmploymentType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class EmployeeResponse {

    private UUID id;
    private UUID userId;
    private String employeeNumber;
    private String firstName;
    private String lastName;
    private String middleName;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String email;
    private String phone;
    private String address;
    private String taxId;
    private String passportNumber;
    private UUID departmentId;
    private String departmentName;
    private UUID positionId;
    private String positionTitle;
    private LocalDate hireDate;
    private EmploymentType employmentType;
    private BigDecimal salary;
    private boolean active;
    private LocalDate dismissalDate;
    private String dismissalReason;
    private LocalDateTime createdAt;
}
