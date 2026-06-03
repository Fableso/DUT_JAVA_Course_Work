package com.hrms.leave.repository;

import com.hrms.leave.domain.model.LeaveBalanceAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LeaveBalanceAdjustmentRepository extends JpaRepository<LeaveBalanceAdjustment, UUID> {
}
