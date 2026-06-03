package com.hrms.payroll.service;

import com.hrms.auth.repository.UserRepository;
import com.hrms.employee.domain.model.Employee;
import com.hrms.employee.exception.EmployeeNotFoundException;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.payroll.domain.model.SalaryRecord;
import com.hrms.payroll.exception.EmployeeNotActiveException;
import com.hrms.payroll.repository.SalaryRecordRepository;
import com.hrms.payroll.service.dto.CurrentSalaryResponse;
import com.hrms.payroll.service.dto.SalaryRecordResponse;
import com.hrms.payroll.service.dto.SetSalaryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class SalaryService {

    private final SalaryRecordRepository salaryRecordRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public SalaryRecordResponse setSalary(UUID employeeId, SetSalaryRequest request, UUID callerUserId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        if (!employee.isActive()) {
            throw new EmployeeNotActiveException(employeeId);
        }

        LocalDate effectiveDate = request.getEffectiveDate() != null
                ? request.getEffectiveDate()
                : LocalDate.now().withDayOfMonth(1).plusMonths(1);

        SalaryRecord record = SalaryRecord.builder()
                .employeeId(employeeId)
                .amount(request.getAmount())
                .effectiveDate(effectiveDate)
                .changedBy(callerUserId)
                .build();
        record = salaryRecordRepository.save(record);

        if (!effectiveDate.isAfter(LocalDate.now())) {
            employee.setSalary(request.getAmount());
            employeeRepository.save(employee);
        }

        String changedByEmail = userRepository.findById(callerUserId)
                .map(u -> u.getEmail())
                .orElse("unknown");

        return toResponse(record, changedByEmail);
    }

    @Transactional(readOnly = true)
    public CurrentSalaryResponse getSalary(UUID employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException(employeeId);
        }

        List<SalaryRecord> all = salaryRecordRepository
                .findByEmployeeIdOrderByEffectiveDateDescCreatedAtDesc(employeeId);

        SalaryRecord current = salaryRecordRepository
                .findCurrentSalaryRecord(employeeId, LocalDate.now())
                .orElse(null);

        List<SalaryRecordResponse> history = all.stream()
                .map(r -> {
                    String email = userRepository.findById(r.getChangedBy())
                            .map(u -> u.getEmail())
                            .orElse("unknown");
                    return toResponse(r, email);
                })
                .toList();

        return CurrentSalaryResponse.builder()
                .employeeId(employeeId)
                .currentAmount(current != null ? current.getAmount() : null)
                .currentEffectiveDate(current != null ? current.getEffectiveDate() : null)
                .history(history)
                .build();
    }

    private SalaryRecordResponse toResponse(SalaryRecord record, String changedByEmail) {
        return SalaryRecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .effectiveDate(record.getEffectiveDate())
                .changedByEmail(changedByEmail)
                .createdAt(record.getCreatedAt())
                .build();
    }
}
