package com.hrms.employee.service;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.exception.EmailAlreadyExistsException;
import com.hrms.auth.repository.UserRepository;
import com.hrms.employee.domain.model.Department;
import com.hrms.employee.domain.model.Employee;
import com.hrms.employee.domain.model.EmployeeChangeHistory;
import com.hrms.employee.domain.model.Position;
import com.hrms.employee.exception.AlreadyDismissedException;
import com.hrms.employee.exception.DepartmentNotFoundException;
import com.hrms.employee.exception.EmployeeEmailAlreadyExistsException;
import com.hrms.employee.exception.EmployeeNotFoundException;
import com.hrms.employee.exception.InvalidHireDateException;
import com.hrms.employee.exception.PositionNotFoundException;
import com.hrms.employee.exception.UnauthorizedEmployeeAccessException;
import com.hrms.employee.repository.DepartmentRepository;
import com.hrms.employee.repository.EmployeeChangeHistoryRepository;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.employee.repository.PositionRepository;
import com.hrms.leave.service.LeaveBalanceService;
import com.hrms.employee.service.dto.ChangeHistoryResponse;
import com.hrms.employee.service.dto.CreateEmployeeRequest;
import com.hrms.employee.service.dto.DismissRequest;
import com.hrms.employee.service.dto.EmployeeResponse;
import com.hrms.employee.service.dto.UpdateContactsRequest;
import com.hrms.employee.service.dto.UpdateEmployeeRequest;
import com.hrms.shared.service.EmailService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final UserRepository userRepository;
    private final EmployeeChangeHistoryRepository changeHistoryRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;
    private final LeaveBalanceService leaveBalanceService;
    private final EmailService emailService;

    private static final String TEMP_PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private String generateTemporaryPassword() {
        StringBuilder sb = new StringBuilder(10);
        sb.append((char) ("ABCDEFGHJKLMNPQRSTUVWXYZ".charAt(SECURE_RANDOM.nextInt(24))));
        sb.append((char) ("abcdefghjkmnpqrstuvwxyz".charAt(SECURE_RANDOM.nextInt(23))));
        sb.append((char) ("23456789".charAt(SECURE_RANDOM.nextInt(8))));
        sb.append('!');
        for (int i = 4; i < 10; i++) {
            sb.append(TEMP_PASSWORD_CHARS.charAt(SECURE_RANDOM.nextInt(TEMP_PASSWORD_CHARS.length())));
        }
        return sb.toString();
    }

    public EmployeeResponse create(CreateEmployeeRequest request) {

        if (request.getHireDate().isBefore(LocalDate.now().minusDays(30))) {
            throw new InvalidHireDateException();
        }

        if (employeeRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new EmployeeEmailAlreadyExistsException(request.getEmail());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException(request.getDepartmentId()));
        Position position = positionRepository.findById(request.getPositionId())
                .orElseThrow(() -> new PositionNotFoundException(request.getPositionId()));

        String temporaryPassword = generateTemporaryPassword();
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(temporaryPassword))
                .role(Role.EMPLOYEE)
                .active(true)
                .mustChangePassword(true)
                .build();
        user = userRepository.save(user);
        log.info("Auto-provisioned user account for employee email={}", request.getEmail());

        Long seq = (Long) entityManager
                .createNativeQuery("SELECT nextval('employee_number_seq')")
                .getSingleResult();
        String employeeNumber = "EMP-%05d".formatted(seq);

        Employee employee = Employee.builder()
                .employeeNumber(employeeNumber)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .middleName(request.getMiddleName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .taxId(request.getTaxId())
                .passportNumber(request.getPassportNumber())
                .departmentId(request.getDepartmentId())
                .positionId(request.getPositionId())
                .userId(user.getId())
                .hireDate(request.getHireDate())
                .employmentType(request.getEmploymentType())
                .salary(request.getSalary())
                .active(true)
                .build();

        employee = employeeRepository.save(employee);
        leaveBalanceService.initForEmployee(employee.getId(), request.getHireDate().getYear());

        String fullName = request.getFirstName() + " " + request.getLastName();
        emailService.sendWelcomeEmail(request.getEmail(), fullName, temporaryPassword);

        return toResponse(employee, department, position);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll(boolean includeInactive) {
        List<Employee> employees = includeInactive
                ? employeeRepository.findAll()
                : employeeRepository.findAllByActiveTrue();
        return employees.stream()
                .map(emp -> {
                    Department dept = departmentRepository.findById(emp.getDepartmentId()).orElse(null);
                    Position pos = positionRepository.findById(emp.getPositionId()).orElse(null);
                    return toResponse(emp, dept, pos);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(UUID id) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        Department dept = departmentRepository.findById(emp.getDepartmentId()).orElse(null);
        Position pos = positionRepository.findById(emp.getPositionId()).orElse(null);
        return toResponse(emp, dept, pos);
    }

    public EmployeeResponse update(UUID id, UpdateEmployeeRequest request, UUID callerUserId) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException(request.getDepartmentId()));
        Position position = positionRepository.findById(request.getPositionId())
                .orElseThrow(() -> new PositionNotFoundException(request.getPositionId()));

        if (!Objects.equals(emp.getDepartmentId(), request.getDepartmentId())) {
            Department oldDept = departmentRepository.findById(emp.getDepartmentId()).orElse(null);
            changeHistoryRepository.save(EmployeeChangeHistory.builder()
                    .employeeId(emp.getId())
                    .changedBy(callerUserId)
                    .fieldName("departmentId")
                    .oldValue(emp.getDepartmentId() != null ? emp.getDepartmentId().toString() : null)
                    .newValue(request.getDepartmentId().toString())
                    .oldLabel(oldDept != null ? oldDept.getName() : null)
                    .newLabel(department.getName())
                    .build());
        }
        if (!Objects.equals(emp.getPositionId(), request.getPositionId())) {
            Position oldPos = positionRepository.findById(emp.getPositionId()).orElse(null);
            changeHistoryRepository.save(EmployeeChangeHistory.builder()
                    .employeeId(emp.getId())
                    .changedBy(callerUserId)
                    .fieldName("positionId")
                    .oldValue(emp.getPositionId() != null ? emp.getPositionId().toString() : null)
                    .newValue(request.getPositionId().toString())
                    .oldLabel(oldPos != null ? oldPos.getTitle() : null)
                    .newLabel(position.getTitle())
                    .build());
        }

        emp.setFirstName(request.getFirstName());
        emp.setLastName(request.getLastName());
        emp.setMiddleName(request.getMiddleName());
        emp.setDateOfBirth(request.getDateOfBirth());
        emp.setGender(request.getGender());
        emp.setPhone(request.getPhone());
        emp.setAddress(request.getAddress());
        emp.setDepartmentId(request.getDepartmentId());
        emp.setPositionId(request.getPositionId());
        emp.setHireDate(request.getHireDate());
        emp.setEmploymentType(request.getEmploymentType());

        return toResponse(employeeRepository.save(emp), department, position);
    }

    public EmployeeResponse updateContacts(UUID id, UpdateContactsRequest request, UUID callerUserId, Role callerRole) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        if (callerRole == Role.EMPLOYEE && !Objects.equals(emp.getUserId(), callerUserId)) {
            throw new UnauthorizedEmployeeAccessException();
        }

        emp.setPhone(request.getPhone());
        emp.setAddress(request.getAddress());

        Department dept = departmentRepository.findById(emp.getDepartmentId()).orElse(null);
        Position pos = positionRepository.findById(emp.getPositionId()).orElse(null);
        return toResponse(employeeRepository.save(emp), dept, pos);
    }

    @Transactional(readOnly = true)
    public List<ChangeHistoryResponse> getHistory(UUID id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        return changeHistoryRepository.findByEmployeeIdOrderByChangedAtDesc(id).stream()
                .map(h -> {
                    String callerEmail = userRepository.findById(h.getChangedBy())
                            .map(u -> u.getEmail()).orElse("unknown");
                    return ChangeHistoryResponse.builder()
                            .id(h.getId())
                            .fieldName(h.getFieldName())
                            .oldValue(h.getOldValue())
                            .newValue(h.getNewValue())
                            .oldLabel(h.getOldLabel())
                            .newLabel(h.getNewLabel())
                            .changedByEmail(callerEmail)
                            .changedAt(h.getChangedAt())
                            .build();
                })
                .toList();
    }

    public EmployeeResponse dismiss(UUID id, DismissRequest request, UUID callerUserId) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        if (!emp.isActive()) {
            throw new AlreadyDismissedException(id);
        }

        if (request.getDismissalDate().isBefore(emp.getHireDate())) {
            throw new InvalidHireDateException("Dismissal date cannot be before hire date");
        }
        if (request.getDismissalDate().isAfter(LocalDate.now().plusDays(30))) {
            throw new InvalidHireDateException("Dismissal date cannot be more than 30 days in the future");
        }

        emp.setActive(false);
        emp.setDismissalDate(request.getDismissalDate());
        emp.setDismissalReason(request.getReason());

        userRepository.findById(emp.getUserId()).ifPresent(user -> {
            user.setActive(false);
            userRepository.save(user);
        });

        changeHistoryRepository.save(EmployeeChangeHistory.builder()
                .employeeId(emp.getId())
                .changedBy(callerUserId)
                .fieldName("status")
                .oldValue("active")
                .newValue("dismissed")
                .oldLabel("Active")
                .newLabel(request.getReason())
                .build());

        Department dept = departmentRepository.findById(emp.getDepartmentId()).orElse(null);
        Position pos = positionRepository.findById(emp.getPositionId()).orElse(null);
        return toResponse(employeeRepository.save(emp), dept, pos);
    }

    private EmployeeResponse toResponse(Employee emp, Department dept, Position pos) {
        String fullName = emp.getLastName() + " " + emp.getFirstName()
                + (emp.getMiddleName() != null ? " " + emp.getMiddleName() : "");
        return EmployeeResponse.builder()
                .id(emp.getId())
                .userId(emp.getUserId())
                .employeeNumber(emp.getEmployeeNumber())
                .firstName(emp.getFirstName())
                .lastName(emp.getLastName())
                .middleName(emp.getMiddleName())
                .fullName(fullName)
                .dateOfBirth(emp.getDateOfBirth())
                .gender(emp.getGender())
                .email(emp.getEmail())
                .phone(emp.getPhone())
                .address(emp.getAddress())
                .taxId(emp.getTaxId())
                .passportNumber(emp.getPassportNumber())
                .departmentId(emp.getDepartmentId())
                .departmentName(dept != null ? dept.getName() : null)
                .positionId(emp.getPositionId())
                .positionTitle(pos != null ? pos.getTitle() : null)
                .hireDate(emp.getHireDate())
                .employmentType(emp.getEmploymentType())
                .salary(emp.getSalary())
                .active(emp.isActive())
                .dismissalDate(emp.getDismissalDate())
                .dismissalReason(emp.getDismissalReason())
                .createdAt(emp.getCreatedAt())
                .build();
    }
}
