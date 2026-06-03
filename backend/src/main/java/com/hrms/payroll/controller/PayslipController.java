package com.hrms.payroll.controller;

import com.hrms.auth.security.UserPrincipal;
import com.hrms.payroll.service.PayslipService;
import com.hrms.payroll.service.dto.PayslipResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/payslips")
@RequiredArgsConstructor
@Tag(name = "Payslips", description = "Employee payslip endpoints")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("isAuthenticated()")
public class PayslipController {

    private final PayslipService payslipService;

    @Operation(summary = "Get own payslips — list of all months")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List returned"),
            @ApiResponse(responseCode = "404", description = "No employee record linked to current user"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/my")
    public List<PayslipResponse> getMyPayslips(@AuthenticationPrincipal UserPrincipal principal) {
        return payslipService.getMyPayslips(principal.getId());
    }

    @Operation(summary = "Get detail of one own payslip")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payslip returned"),
            @ApiResponse(responseCode = "403", description = "Access denied — not your payslip"),
            @ApiResponse(responseCode = "404", description = "Not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/my/{recordId}")
    public PayslipResponse getMyPayslip(
            @PathVariable UUID recordId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return payslipService.getMyPayslip(recordId, principal.getId(), principal.getRole());
    }

    @Operation(summary = "Download own confirmed payslip as PDF")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "PDF returned"),
            @ApiResponse(responseCode = "409", description = "Payslip is not confirmed yet"),
            @ApiResponse(responseCode = "403", description = "Access denied — not your payslip"),
            @ApiResponse(responseCode = "404", description = "Not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/my/{recordId}/pdf")
    public ResponseEntity<byte[]> downloadMyPayslipPdf(
            @PathVariable UUID recordId,
            @AuthenticationPrincipal UserPrincipal principal) {
        byte[] pdfBytes = payslipService.generatePayslipPdf(recordId, principal.getId(), principal.getRole());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment().filename("payslip-" + recordId + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    @Operation(summary = "Get payslips for any employee — ACCOUNTANT/HR_MANAGER only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List returned"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT', 'HR_MANAGER')")
    public List<PayslipResponse> getEmployeePayslips(
            @PathVariable UUID employeeId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return payslipService.getEmployeePayslips(employeeId, principal.getRole());
    }
}
