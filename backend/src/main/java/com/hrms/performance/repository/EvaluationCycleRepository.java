package com.hrms.performance.repository;

import com.hrms.performance.domain.model.CycleStatus;
import com.hrms.performance.domain.model.CycleType;
import com.hrms.performance.domain.model.EvaluationCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EvaluationCycleRepository extends JpaRepository<EvaluationCycle, UUID> {

    List<EvaluationCycle> findAllByOrderByCreatedAtDesc();

    boolean existsByTypeAndStatus(CycleType type, CycleStatus status);
}
