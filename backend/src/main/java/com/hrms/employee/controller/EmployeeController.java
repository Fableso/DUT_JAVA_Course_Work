package com.hrms.employee.controller;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.security.UserPrincipal;
import com.hrms.employee.service.EmployeeService;
import com.hrms.employee.service.dto.ChangeHistoryResponse;
import com.hrms.employee.service.dto.CreateEmployeeRequest;
import com.hrms.employee.service.dto.DismissRequest;
import com.hrms.employee.service.dto.EmployeeResponse;
import com.hrms.employee.service.dto.UpdateContactsRequest;
import com.hrms.employee.service.dto.UpdateEmployeeRequest;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {

    private final EmployeeService employeeService;

    private boolean isEmployeeRole(UserPrincipal principal) {
        return principal.getRole() == Role.EMPLOYEE;
    }

    @Operation(summary = "Create a new employee (auto-provisions user account)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employee created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Department or Position not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public EmployeeResponse create(@Valid @RequestBody CreateEmployeeRequest request) {
        return employeeService.create(request);
    }

    @Operation(summary = "Get all employees")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of employees"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'DEPT_MANAGER')")
    public List<EmployeeResponse> getAll(
            @RequestParam(defaultValue = "false") boolean includeInactive,
            @AuthenticationPrincipal UserPrincipal principal) {
        Role callerRole = principal.getRole();
        boolean effectiveInclude = includeInactive
                && (callerRole == Role.ADMIN || callerRole == Role.HR_MANAGER);
        return employeeService.findAll(effectiveInclude);
    }

    @Operation(summary = "Get employee by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee found"),
            @ApiResponse(responseCode = "404", description = "Employee not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'DEPT_MANAGER', 'EMPLOYEE')")
    public EmployeeResponse getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        EmployeeResponse response = employeeService.findById(id);
        if (isEmployeeRole(principal)) {
            response.setSalary(null);
        }
        return response;
    }

    @Operation(summary = "Update employee profile (HR/Admin full edit)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Employee/Department/Position not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public EmployeeResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEmployeeRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return employeeService.update(id, request, principal.getId());
    }

    @Operation(summary = "Update own contacts (phone + address) — Employee self-service")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contacts updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Cannot edit another employee's contacts"),
            @ApiResponse(responseCode = "404", description = "Employee not found")
    })
    @PatchMapping("/{id}/contacts")
    @PreAuthorize("isAuthenticated()")
    public EmployeeResponse updateContacts(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateContactsRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Role callerRole = principal.getRole();
        EmployeeResponse response = employeeService.updateContacts(id, request, principal.getId(), callerRole);
        if (isEmployeeRole(principal)) {
            response.setSalary(null);
        }
        return response;
    }

    @Operation(summary = "Get change history for department/position (HR/Admin)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "History returned"),
            @ApiResponse(responseCode = "404", description = "Employee not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public List<ChangeHistoryResponse> getHistory(@PathVariable UUID id) {
        return employeeService.getHistory(id);
    }

    @Operation(summary = "Dismiss employee — deactivates employee and linked user account")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee dismissed"),
            @ApiResponse(responseCode = "400", description = "Validation / date error"),
            @ApiResponse(responseCode = "404", description = "Employee not found"),
            @ApiResponse(responseCode = "409", description = "Employee already dismissed"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PostMapping("/{id}/dismiss")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public EmployeeResponse dismiss(
            @PathVariable UUID id,
            @Valid @RequestBody DismissRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return employeeService.dismiss(id, request, principal.getId());
    }
}
