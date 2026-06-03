package com.hrms.payroll.controller;

import com.hrms.auth.security.UserPrincipal;
import com.hrms.payroll.service.PayrollCalculationService;
import com.hrms.payroll.service.dto.CalculationSummaryResponse;
import com.hrms.payroll.service.dto.PayrollRecordResponse;
import com.hrms.payroll.service.dto.RunCalculationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/calculations")
@RequiredArgsConstructor
@Tag(name = "Payroll Calculations", description = "Monthly payroll calculation and statement endpoints")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER', 'ACCOUNTANT')")
public class PayrollCalculationController {

    private final PayrollCalculationService calculationService;

    @Operation(summary = "Run payroll calculation for a period")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Calculation created or re-calculated"),
            @ApiResponse(responseCode = "409", description = "Period already confirmed"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    public CalculationSummaryResponse runCalculation(
            @Valid @RequestBody RunCalculationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return calculationService.runCalculation(request, principal.getId());
    }

    @Operation(summary = "List all payroll calculations (HR_MANAGER sees confirmed only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping
    public List<CalculationSummaryResponse> listAll(@AuthenticationPrincipal UserPrincipal principal) {
        return calculationService.listAll(principal.getRole());
    }

    @Operation(summary = "Get payroll calculation by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found"),
            @ApiResponse(responseCode = "404", description = "Not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping("/{id}")
    public CalculationSummaryResponse getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return calculationService.getById(id, principal.getRole());
    }

    @Operation(summary = "Get all employee records for a calculation, optionally filtered by department")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Records returned"),
            @ApiResponse(responseCode = "404", description = "Calculation not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping("/{id}/records")
    public List<PayrollRecordResponse> getRecords(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID departmentId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return calculationService.getRecords(id, departmentId, principal.getRole());
    }

    @Operation(summary = "Confirm payment — changes status from DRAFT to CONFIRMED")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment confirmed"),
            @ApiResponse(responseCode = "409", description = "Already confirmed"),
            @ApiResponse(responseCode = "404", description = "Not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden — ACCOUNTANT only")
    })
    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'ACCOUNTANT')")
    public CalculationSummaryResponse confirmPayment(@PathVariable UUID id) {
        return calculationService.confirmPayment(id);
    }

    @Operation(summary = "Download confirmed payroll statement as PDF")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "PDF returned"),
            @ApiResponse(responseCode = "409", description = "Statement is not confirmed yet"),
            @ApiResponse(responseCode = "404", description = "Not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable UUID id) {
        byte[] pdfBytes = calculationService.generatePdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment().filename("payroll-statement-" + id + ".pdf").build());
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }
}
