package com.hrms.payroll.repository;

import com.hrms.payroll.domain.model.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, UUID> {

    List<SalaryRecord> findByEmployeeIdOrderByEffectiveDateDescCreatedAtDesc(UUID employeeId);

    @Query("SELECT s FROM SalaryRecord s WHERE s.employeeId = :employeeId AND s.effectiveDate <= :asOf ORDER BY s.effectiveDate DESC, s.createdAt DESC LIMIT 1")
    Optional<SalaryRecord> findCurrentSalaryRecord(@Param("employeeId") UUID employeeId, @Param("asOf") LocalDate asOf);
}
