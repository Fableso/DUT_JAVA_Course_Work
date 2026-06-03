package com.hrms.leave.service;

import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.leave.domain.model.LeaveBalance;
import com.hrms.leave.domain.model.LeaveBalanceAdjustment;
import com.hrms.leave.repository.LeaveBalanceAdjustmentRepository;
import com.hrms.leave.repository.LeaveBalanceRepository;
import com.hrms.leave.service.dto.AdjustBalanceRequest;
import com.hrms.leave.service.dto.LeaveBalanceResponse;
import com.hrms.shared.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveBalanceAdjustmentRepository adjustmentRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public LeaveBalanceResponse getBalance(UUID employeeId, int year) {
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year)
                .orElseGet(() -> LeaveBalance.builder()
                        .employeeId(employeeId)
                        .year(year)
                        .totalDays(24)
                        .usedDays(0)
                        .build());
        return toResponse(balance);
    }

    @Transactional(readOnly = true)
    public LeaveBalanceResponse getBalanceForUser(UUID userId, int year) {
        UUID employeeId = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("No employee record for this user"))
                .getId();
        return getBalance(employeeId, year);
    }

    public LeaveBalanceResponse adjust(UUID employeeId, AdjustBalanceRequest request, int year, UUID adjustedBy) {
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year)
                .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                        .employeeId(employeeId).year(year).totalDays(24).usedDays(0).build()));
        balance.setTotalDays(balance.getTotalDays() + request.delta());
        if (balance.getTotalDays() < 0) balance.setTotalDays(0);
        LeaveBalance saved = leaveBalanceRepository.save(balance);
        adjustmentRepository.save(LeaveBalanceAdjustment.builder()
                .employeeId(employeeId).year(year).delta(request.delta())
                .reason(request.reason()).adjustedBy(adjustedBy).build());
        return toResponse(saved);
    }

    public void accrueForYear(int year) {
        employeeRepository.findAllByActiveTrue().forEach(employee -> {
            leaveBalanceRepository.findByEmployeeIdAndYear(employee.getId(), year)
                    .ifPresentOrElse(
                            b -> { b.setTotalDays(24); b.setUsedDays(0); leaveBalanceRepository.save(b); },
                            () -> leaveBalanceRepository.save(LeaveBalance.builder()
                                    .employeeId(employee.getId()).year(year).totalDays(24).usedDays(0).build())
                    );
        });
        log.info("Accrued 24 vacation days for year {} to all active employees", year);
    }

    public void deductDays(UUID employeeId, int year, int days) {
        LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year)
                .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                        .employeeId(employeeId).year(year).totalDays(24).usedDays(0).build()));
        balance.setUsedDays(balance.getUsedDays() + days);
        leaveBalanceRepository.save(balance);
    }

    public void restoreDays(UUID employeeId, int year, int days) {
        leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year).ifPresent(b -> {
            b.setUsedDays(Math.max(0, b.getUsedDays() - days));
            leaveBalanceRepository.save(b);
        });
    }

    public void initForEmployee(UUID employeeId, int year) {
        leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year)
                .orElseGet(() -> leaveBalanceRepository.save(LeaveBalance.builder()
                        .employeeId(employeeId).year(year).totalDays(24).usedDays(0).build()));
    }

    private LeaveBalanceResponse toResponse(LeaveBalance b) {
        return new LeaveBalanceResponse(b.getEmployeeId(), b.getYear(), b.getTotalDays(), b.getUsedDays(),
                Math.max(0, b.getTotalDays() - b.getUsedDays()));
    }
}
