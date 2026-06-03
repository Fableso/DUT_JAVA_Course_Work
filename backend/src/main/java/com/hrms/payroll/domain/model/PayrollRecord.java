package com.hrms.payroll.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "payroll_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "calculation_id", nullable = false)
    private UUID calculationId;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "employee_number", nullable = false, length = 20)
    private String employeeNumber;

    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Column(name = "gross_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "income_tax", nullable = false, precision = 12, scale = 2)
    private BigDecimal incomeTax;

    @Column(name = "military_levy", nullable = false, precision = 12, scale = 2)
    private BigDecimal militaryLevy;

    @Column(name = "esv_employer", nullable = false, precision = 12, scale = 2)
    private BigDecimal esvEmployer;

    @Column(name = "net_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal netAmount;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "department_name", length = 255)
    private String departmentName;

    @Column(name = "vacation_days", nullable = false)
    @Builder.Default
    private int vacationDays = 0;

    @Column(name = "sick_days", nullable = false)
    @Builder.Default
    private int sickDays = 0;
}
