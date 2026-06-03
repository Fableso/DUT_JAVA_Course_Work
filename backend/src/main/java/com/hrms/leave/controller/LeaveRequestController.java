package com.hrms.leave.controller;

import com.hrms.auth.security.UserPrincipal;
import com.hrms.leave.service.LeaveRequestService;
import com.hrms.leave.service.dto.LeaveRequestResponse;
import com.hrms.leave.service.dto.RejectLeaveRequest;
import com.hrms.leave.service.dto.SubmitLeaveRequest;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/v1/leave/requests")
@RequiredArgsConstructor
@Tag(name = "Leave Requests", description = "Leave request management")
@PreAuthorize("isAuthenticated()")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;

    @Operation(summary = "Submit a leave request")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequestResponse submit(
            @Valid @RequestBody SubmitLeaveRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return leaveRequestService.submit(principal.getId(), request);
    }

    @Operation(summary = "Get my leave requests")
    @GetMapping("/my")
    public List<LeaveRequestResponse> getMyLeaves(@AuthenticationPrincipal UserPrincipal principal) {
        return leaveRequestService.getMyLeaves(principal.getId());
    }

    @Operation(summary = "Cancel my leave request")
    @PostMapping("/{id}/cancel")
    public LeaveRequestResponse cancel(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return leaveRequestService.cancel(id, principal.getId());
    }

    @Operation(summary = "Get pending leave requests (DEPT_MANAGER/HR_MANAGER scope)")
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public List<LeaveRequestResponse> getPending(@AuthenticationPrincipal UserPrincipal principal) {
        return leaveRequestService.getPendingForManager(principal.getId(), principal.getRole());
    }

    @Operation(summary = "Get requests awaiting HR final approval")
    @GetMapping("/hr-queue")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER')")
    public List<LeaveRequestResponse> getHrQueue() {
        return leaveRequestService.getAllPendingForHrQueue();
    }

    @Operation(summary = "Get all leave requests (HR_MANAGER/ADMIN)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER')")
    public List<LeaveRequestResponse> getAll() {
        return leaveRequestService.getAllLeaves();
    }

    @Operation(summary = "Approve leave request (step 1 — manager)")
    @PostMapping("/{id}/approve-manager")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public LeaveRequestResponse approveByManager(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return leaveRequestService.approveByManager(id, principal.getId(), principal.getRole());
    }

    @Operation(summary = "Final approval (HR_MANAGER)")
    @PostMapping("/{id}/approve-hr")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER')")
    public LeaveRequestResponse approveByHr(@PathVariable UUID id) {
        return leaveRequestService.approveByHr(id);
    }

    @Operation(summary = "Reject leave request")
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public LeaveRequestResponse reject(
            @PathVariable UUID id,
            @Valid @RequestBody RejectLeaveRequest dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        return leaveRequestService.reject(id, dto, principal.getId(), principal.getRole());
    }
}
