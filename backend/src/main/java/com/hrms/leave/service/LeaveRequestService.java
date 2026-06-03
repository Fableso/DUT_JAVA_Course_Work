package com.hrms.leave.service;

import com.hrms.auth.domain.model.Role;
import com.hrms.employee.domain.model.Employee;
import com.hrms.employee.repository.DepartmentRepository;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.leave.domain.model.LeaveRequest;
import com.hrms.leave.domain.model.LeaveStatus;
import com.hrms.leave.domain.model.LeaveType;
import com.hrms.leave.exception.InvalidLeaveDateException;
import com.hrms.leave.exception.LeaveOverlapException;
import com.hrms.leave.exception.LeaveRequestNotFoundException;
import com.hrms.leave.exception.LeaveStatusException;
import com.hrms.leave.repository.LeaveRequestRepository;
import com.hrms.leave.service.dto.LeaveRequestResponse;
import com.hrms.leave.service.dto.RejectLeaveRequest;
import com.hrms.leave.service.dto.SubmitLeaveRequest;
import com.hrms.shared.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceService leaveBalanceService;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public LeaveRequestResponse submit(UUID userId, SubmitLeaveRequest request) {
        Employee employee = resolveEmployee(userId);

        LocalDate start = request.startDate();
        LocalDate end = request.endDate();

        if (end.isBefore(start)) {
            throw new InvalidLeaveDateException("End date must not be before start date");
        }
        if (request.type() == LeaveType.SICK_LEAVE) {
            if (start.isBefore(LocalDate.now().minusDays(5))) {
                throw new InvalidLeaveDateException("Sick leave can be backdated at most 5 days");
            }
        } else {
            if (start.isBefore(LocalDate.now())) {
                throw new InvalidLeaveDateException("Vacation start date must not be in the past");
            }
        }

        if (leaveRequestRepository.existsOverlapping(employee.getId(), start, end)) {
            throw new LeaveOverlapException();
        }

        int days = calculateDays(request.type(), start, end);
        LeaveRequest saved = leaveRequestRepository.save(LeaveRequest.builder()
                .employeeId(employee.getId())
                .type(request.type())
                .startDate(start)
                .endDate(end)
                .daysCount(days)
                .status(LeaveStatus.PENDING)
                .build());

        return toResponse(saved, employee);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getMyLeaves(UUID userId) {
        Employee employee = resolveEmployee(userId);
        return enrich(leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employee.getId()));
    }

    public LeaveRequestResponse cancel(UUID requestId, UUID userId) {
        LeaveRequest req = findById(requestId);
        Employee employee = resolveEmployee(userId);
        if (!req.getEmployeeId().equals(employee.getId())) {
            throw new AccessDeniedException("Not your leave request");
        }
        if (req.getStatus() != LeaveStatus.PENDING) {
            throw new LeaveStatusException("Only PENDING requests can be cancelled");
        }
        req.setStatus(LeaveStatus.CANCELLED);
        return toResponse(leaveRequestRepository.save(req), employee);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getPendingForManager(UUID userId, Role role) {
        if (role == Role.HR_MANAGER || role == Role.ADMIN) {
            return enrich(leaveRequestRepository.findByStatusOrderByCreatedAtDesc(LeaveStatus.PENDING));
        }

        Employee manager = resolveEmployee(userId);
        List<UUID> deptEmployeeIds = employeeRepository.findAllByActiveTrue().stream()
                .filter(e -> e.getDepartmentId().equals(manager.getDepartmentId()))
                .map(Employee::getId)
                .toList();
        return enrich(leaveRequestRepository.findByEmployeeIdInAndStatusOrderByCreatedAtDesc(
                deptEmployeeIds, LeaveStatus.PENDING));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllPendingForHrQueue() {
        return enrich(leaveRequestRepository.findByStatusOrderByCreatedAtDesc(LeaveStatus.APPROVED_BY_MANAGER));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getAllLeaves() {
        return enrich(leaveRequestRepository.findAllByOrderByCreatedAtDesc());
    }

    public LeaveRequestResponse approveByManager(UUID requestId, UUID userId, Role role) {
        LeaveRequest req = findById(requestId);
        if (role != Role.HR_MANAGER && role != Role.ADMIN) {
            Employee manager = resolveEmployee(userId);
            Employee emp = employeeRepository.findById(req.getEmployeeId())
                    .orElseThrow(() -> new EntityNotFoundException("Employee not found"));
            if (!emp.getDepartmentId().equals(manager.getDepartmentId())) {
                throw new AccessDeniedException("Cannot approve requests outside your department");
            }
        }
        if (req.getStatus() != LeaveStatus.PENDING) {
            throw new LeaveStatusException("Only PENDING requests can be approved by manager");
        }
        req.setStatus(LeaveStatus.APPROVED_BY_MANAGER);
        return toResponse(leaveRequestRepository.save(req), null);
    }

    public LeaveRequestResponse approveByHr(UUID requestId) {
        LeaveRequest req = findById(requestId);
        if (req.getStatus() != LeaveStatus.PENDING && req.getStatus() != LeaveStatus.APPROVED_BY_MANAGER) {
            throw new LeaveStatusException("Request must be PENDING or APPROVED_BY_MANAGER for HR approval");
        }
        req.setStatus(LeaveStatus.APPROVED);
        LeaveRequest saved = leaveRequestRepository.save(req);

        if (req.getType() == LeaveType.VACATION) {
            leaveBalanceService.deductDays(req.getEmployeeId(), req.getStartDate().getYear(), req.getDaysCount());
        }
        return toResponse(saved, null);
    }

    public LeaveRequestResponse reject(UUID requestId, RejectLeaveRequest dto, UUID userId, Role role) {
        LeaveRequest req = findById(requestId);
        if (role == Role.DEPT_MANAGER) {
            Employee manager = resolveEmployee(userId);
            Employee emp = employeeRepository.findById(req.getEmployeeId())
                    .orElseThrow(() -> new EntityNotFoundException("Employee not found"));
            if (!emp.getDepartmentId().equals(manager.getDepartmentId())) {
                throw new AccessDeniedException("Cannot reject requests outside your department");
            }
            if (req.getStatus() != LeaveStatus.PENDING) {
                throw new LeaveStatusException("Manager can only reject PENDING requests");
            }
        }
        LeaveStatus prevStatus = req.getStatus();
        req.setStatus(LeaveStatus.REJECTED);
        req.setRejectionReason(dto.reason());
        LeaveRequest saved = leaveRequestRepository.save(req);

        if (prevStatus == LeaveStatus.APPROVED && req.getType() == LeaveType.VACATION) {
            leaveBalanceService.restoreDays(req.getEmployeeId(), req.getStartDate().getYear(), req.getDaysCount());
        }
        return toResponse(saved, null);
    }

    private int calculateDays(LeaveType type, LocalDate start, LocalDate end) {
        if (type == LeaveType.SICK_LEAVE) {
            return (int) (end.toEpochDay() - start.toEpochDay() + 1);
        }
        int count = 0;
        LocalDate d = start;
        while (!d.isAfter(end)) {
            DayOfWeek dow = d.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                count++;
            }
            d = d.plusDays(1);
        }
        return count;
    }

    private Employee resolveEmployee(UUID userId) {
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("No employee record for this user"));
    }

    private LeaveRequest findById(UUID id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new LeaveRequestNotFoundException(id));
    }

    private List<LeaveRequestResponse> enrich(List<LeaveRequest> requests) {
        List<UUID> empIds = requests.stream().map(LeaveRequest::getEmployeeId).distinct().toList();
        Map<UUID, Employee> empMap = employeeRepository.findAllById(empIds).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        Map<UUID, String> deptNames = new java.util.HashMap<>();
        empMap.values().forEach(e -> {
            if (!deptNames.containsKey(e.getDepartmentId())) {
                departmentRepository.findById(e.getDepartmentId())
                        .ifPresent(d -> deptNames.put(e.getDepartmentId(), d.getName()));
            }
        });
        return requests.stream()
                .map(r -> {
                    Employee e = empMap.get(r.getEmployeeId());
                    String fullName = e != null ? e.getLastName() + " " + e.getFirstName() + (e.getMiddleName() != null ? " " + e.getMiddleName() : "") : "Unknown";
                    String deptName = e != null ? deptNames.get(e.getDepartmentId()) : null;
                    return new LeaveRequestResponse(r.getId(), r.getEmployeeId(), fullName, deptName,
                            r.getType(), r.getStartDate(), r.getEndDate(), r.getDaysCount(),
                            r.getStatus(), r.getRejectionReason(), r.getCreatedAt());
                })
                .toList();
    }

    private LeaveRequestResponse toResponse(LeaveRequest r, Employee emp) {
        if (emp == null) {
            emp = employeeRepository.findById(r.getEmployeeId()).orElse(null);
        }
        String fullName = emp != null ? emp.getLastName() + " " + emp.getFirstName() + (emp.getMiddleName() != null ? " " + emp.getMiddleName() : "") : "Unknown";
        String deptName = emp != null ? departmentRepository.findById(emp.getDepartmentId())
                .map(d -> d.getName()).orElse(null) : null;
        return new LeaveRequestResponse(r.getId(), r.getEmployeeId(), fullName, deptName,
                r.getType(), r.getStartDate(), r.getEndDate(), r.getDaysCount(),
                r.getStatus(), r.getRejectionReason(), r.getCreatedAt());
    }
}
