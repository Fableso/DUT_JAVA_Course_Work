package com.hrms.payroll.repository;

import com.hrms.payroll.domain.model.PayrollRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PayrollRecordRepository extends JpaRepository<PayrollRecord, UUID> {

    List<PayrollRecord> findByCalculationIdOrderByFullNameAsc(UUID calculationId);

    List<PayrollRecord> findByCalculationIdAndDepartmentIdOrderByFullNameAsc(UUID calculationId, UUID departmentId);

    void deleteByCalculationId(UUID calculationId);

    List<PayrollRecord> findByEmployeeId(UUID employeeId);
}
