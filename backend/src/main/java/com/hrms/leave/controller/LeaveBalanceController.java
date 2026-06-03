package com.hrms.leave.controller;

import com.hrms.auth.security.UserPrincipal;
import com.hrms.leave.service.LeaveBalanceService;
import com.hrms.leave.service.dto.AdjustBalanceRequest;
import com.hrms.leave.service.dto.LeaveBalanceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leave/balances")
@RequiredArgsConstructor
@Tag(name = "Leave Balances", description = "Leave balance management")
@PreAuthorize("isAuthenticated()")
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    @Operation(summary = "Get my leave balance")
    @GetMapping("/my")
    public LeaveBalanceResponse getMyBalance(
            @RequestParam(defaultValue = "0") int year,
            @AuthenticationPrincipal UserPrincipal principal) {
        int y = year == 0 ? LocalDate.now().getYear() : year;
        return leaveBalanceService.getBalanceForUser(principal.getId(), y);
    }

    @Operation(summary = "Get leave balance for employee (HR_MANAGER/ADMIN)")
    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER')")
    public LeaveBalanceResponse getBalance(
            @PathVariable UUID employeeId,
            @RequestParam(defaultValue = "0") int year) {
        int y = year == 0 ? LocalDate.now().getYear() : year;
        return leaveBalanceService.getBalance(employeeId, y);
    }

    @Operation(summary = "Manually adjust leave balance (HR_MANAGER/ADMIN)")
    @PostMapping("/{employeeId}/adjust")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER')")
    public LeaveBalanceResponse adjust(
            @PathVariable UUID employeeId,
            @RequestParam(defaultValue = "0") int year,
            @Valid @RequestBody AdjustBalanceRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        int y = year == 0 ? LocalDate.now().getYear() : year;
        return leaveBalanceService.adjust(employeeId, request, y, principal.getId());
    }

    @Operation(summary = "Accrue 24 vacation days for all active employees (year-end reset)")
    @PostMapping("/accrue")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER')")
    public void accrueForYear(@RequestParam int year) {
        leaveBalanceService.accrueForYear(year);
    }
}
