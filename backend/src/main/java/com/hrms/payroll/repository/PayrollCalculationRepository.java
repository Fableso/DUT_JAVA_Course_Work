package com.hrms.payroll.repository;

import com.hrms.payroll.domain.model.PayrollCalculation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PayrollCalculationRepository extends JpaRepository<PayrollCalculation, UUID> {

    Optional<PayrollCalculation> findByYearAndMonth(int year, int month);

    List<PayrollCalculation> findAllByOrderByYearDescMonthDesc();
}
