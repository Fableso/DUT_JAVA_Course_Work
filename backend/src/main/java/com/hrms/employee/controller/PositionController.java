package com.hrms.employee.controller;

import com.hrms.employee.service.PositionService;
import com.hrms.employee.service.dto.PositionRequest;
import com.hrms.employee.service.dto.PositionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/positions")
@RequiredArgsConstructor
@Tag(name = "Positions", description = "Position management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class PositionController {

    private final PositionService positionService;

    @Operation(summary = "Get all positions")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of positions"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<PositionResponse> getAll() {
        return positionService.findAll();
    }

    @Operation(summary = "Get position by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Position found"),
            @ApiResponse(responseCode = "404", description = "Position not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public PositionResponse getById(@PathVariable UUID id) {
        return positionService.findById(id);
    }

    @Operation(summary = "Create a new position")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Position created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "409", description = "Position title already exists"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public PositionResponse create(@Valid @RequestBody PositionRequest request) {
        return positionService.create(request);
    }

    @Operation(summary = "Update a position")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Position updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Position not found"),
            @ApiResponse(responseCode = "409", description = "Position title already exists"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public PositionResponse update(@PathVariable UUID id, @Valid @RequestBody PositionRequest request) {
        return positionService.update(id, request);
    }

    @Operation(summary = "Delete a position")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Position deleted"),
            @ApiResponse(responseCode = "404", description = "Position not found"),
            @ApiResponse(responseCode = "409", description = "Position has assigned employees"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'HR_MANAGER')")
    public void delete(@PathVariable UUID id) {
        positionService.delete(id);
    }
}
