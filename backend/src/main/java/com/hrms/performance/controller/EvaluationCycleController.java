package com.hrms.performance.controller;

import com.hrms.performance.service.EvaluationCycleService;
import com.hrms.performance.service.dto.CreateCycleRequest;
import com.hrms.performance.service.dto.CycleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/performance/cycles")
@RequiredArgsConstructor
@Tag(name = "Performance - Cycles", description = "Evaluation cycle management")
public class EvaluationCycleController {

    private final EvaluationCycleService cycleService;

    @Operation(summary = "Create an evaluation cycle")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cycle created"),
            @ApiResponse(responseCode = "409", description = "Active cycle of this type already exists")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER')")
    public CycleResponse create(@Valid @RequestBody CreateCycleRequest request) {
        return cycleService.createCycle(request);
    }

    @Operation(summary = "List all evaluation cycles")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public List<CycleResponse> list() {
        return cycleService.listCycles();
    }

    @Operation(summary = "Complete an evaluation cycle")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cycle completed"),
            @ApiResponse(responseCode = "404", description = "Cycle not found")
    })
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER')")
    public CycleResponse complete(@PathVariable UUID id) {
        return cycleService.completeCycle(id);
    }
}
