package com.hrms.performance.controller;

import com.hrms.performance.service.PerformanceRatingService;
import com.hrms.performance.service.dto.RateMetricRequest;
import com.hrms.performance.service.dto.RatingResponse;
import com.hrms.auth.security.UserPrincipal;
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
@RequestMapping("/api/v1/performance/ratings")
@RequiredArgsConstructor
@Tag(name = "Performance - Ratings", description = "Performance rating management")
public class PerformanceRatingController {

    private final PerformanceRatingService ratingService;

    @Operation(summary = "Save a draft rating")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public RatingResponse saveDraft(@Valid @RequestBody RateMetricRequest request,
                                    @AuthenticationPrincipal UserPrincipal principal) {
        return ratingService.saveRating(request, principal.getId(), false);
    }

    @Operation(summary = "Finalize a rating")
    @PostMapping("/finalize")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public RatingResponse finalize(@Valid @RequestBody RateMetricRequest request,
                                   @AuthenticationPrincipal UserPrincipal principal) {
        return ratingService.saveRating(request, principal.getId(), true);
    }

    @Operation(summary = "Get ratings for an employee (manager view)")
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
    public List<RatingResponse> getForEmployee(@PathVariable UUID employeeId) {
        return ratingService.getRatingsForEmployee(employeeId);
    }

    @Operation(summary = "Get my finalized ratings")
    @GetMapping("/my")
    public List<RatingResponse> getMy(@AuthenticationPrincipal UserPrincipal principal) {
        return ratingService.getMyFinalizedRatings(principal.getId());
    }
}
