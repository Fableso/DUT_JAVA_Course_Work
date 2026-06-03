package com.hrms.leave.controller;

import com.hrms.leave.service.LeaveCalendarService;
import com.hrms.leave.service.dto.CalendarEventResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leave/calendar")
@RequiredArgsConstructor
@Tag(name = "Leave Calendar", description = "Department absence calendar")
@PreAuthorize("hasAnyRole('ADMIN','HR_MANAGER','DEPT_MANAGER')")
public class LeaveCalendarController {

    private final LeaveCalendarService leaveCalendarService;

    @Operation(summary = "Get approved absences for a department and month")
    @GetMapping
    public List<CalendarEventResponse> getCalendar(
            @RequestParam(required = false) UUID departmentId,
            @RequestParam int year,
            @RequestParam int month) {
        return leaveCalendarService.getCalendar(departmentId, year, month);
    }
}
