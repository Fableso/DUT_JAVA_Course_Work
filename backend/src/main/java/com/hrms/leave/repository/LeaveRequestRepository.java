package com.hrms.leave.repository;

import com.hrms.leave.domain.model.LeaveRequest;
import com.hrms.leave.domain.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {

    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);

    List<LeaveRequest> findByStatusOrderByCreatedAtDesc(LeaveStatus status);

    List<LeaveRequest> findByEmployeeIdInAndStatusOrderByCreatedAtDesc(List<UUID> employeeIds, LeaveStatus status);

    List<LeaveRequest> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(r) > 0 FROM LeaveRequest r WHERE r.employeeId = :employeeId " +
           "AND r.status IN ('PENDING', 'APPROVED_BY_MANAGER', 'APPROVED') " +
           "AND r.startDate <= :endDate AND r.endDate >= :startDate")
    boolean existsOverlapping(
            @Param("employeeId") UUID employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<LeaveRequest> findByEmployeeIdInAndStatusAndStartDateBetween(
            List<UUID> employeeIds, LeaveStatus status,
            LocalDate from, LocalDate to);
}
