package com.hrms.payroll.controller;

import com.hrms.auth.security.UserPrincipal;
import com.hrms.payroll.service.SalaryService;
import com.hrms.payroll.service.dto.CurrentSalaryResponse;
import com.hrms.payroll.service.dto.SalaryRecordResponse;
import com.hrms.payroll.service.dto.SetSalaryRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees/{employeeId}/salary")
@RequiredArgsConstructor
@Tag(name = "Salary", description = "Employee salary management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class SalaryController {

    private final SalaryService salaryService;

    @Operation(summary = "Set or update employee salary")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Salary record created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Employee not found"),
            @ApiResponse(responseCode = "409", description = "Employee is not active"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'ACCOUNTANT')")
    public SalaryRecordResponse setSalary(
            @PathVariable UUID employeeId,
            @Valid @RequestBody SetSalaryRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return salaryService.setSalary(employeeId, request, principal.getId());
    }

    @Operation(summary = "Get current salary and history for an employee")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salary data returned"),
            @ApiResponse(responseCode = "404", description = "Employee not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'ACCOUNTANT')")
    public CurrentSalaryResponse getSalary(@PathVariable UUID employeeId) {
        return salaryService.getSalary(employeeId);
    }
}
