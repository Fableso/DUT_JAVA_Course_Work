package com.hrms.leave.service;

import com.hrms.employee.domain.model.Employee;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.leave.domain.model.LeaveStatus;
import com.hrms.leave.repository.LeaveRequestRepository;
import com.hrms.leave.service.dto.CalendarEventResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class LeaveCalendarService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    public List<CalendarEventResponse> getCalendar(UUID departmentId, int year, int month) {
        LocalDate firstDay = LocalDate.of(year, month, 1);
        LocalDate lastDay = firstDay.withDayOfMonth(firstDay.lengthOfMonth());

        List<Employee> employees = departmentId != null
                ? employeeRepository.findAllByActiveTrue().stream()
                        .filter(e -> e.getDepartmentId().equals(departmentId))
                        .toList()
                : employeeRepository.findAllByActiveTrue();

        List<UUID> empIds = employees.stream().map(Employee::getId).toList();
        Map<UUID, Employee> empMap = employees.stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));

        return leaveRequestRepository
                .findByEmployeeIdInAndStatusAndStartDateBetween(empIds, LeaveStatus.APPROVED, firstDay, lastDay)
                .stream()
                .map(r -> {
                    Employee e = empMap.get(r.getEmployeeId());
                    String fullName = e != null
                            ? e.getLastName() + " " + e.getFirstName() + (e.getMiddleName() != null ? " " + e.getMiddleName() : "")
                            : "Unknown";
                    return new CalendarEventResponse(r.getEmployeeId(), fullName, r.getType(), r.getStartDate(), r.getEndDate());
                })
                .toList();
    }
}
