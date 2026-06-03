package com.hrms.employee.repository;

import com.hrms.employee.domain.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<Employee> findByUserId(UUID userId);

    List<Employee> findAllByActiveTrue();

    List<Employee> findAllByDepartmentId(UUID departmentId);

    int countByDepartmentIdAndActiveTrue(UUID departmentId);

    List<Employee> findByDepartmentIdAndActiveTrue(UUID departmentId);

    int countByPositionIdAndActiveTrue(UUID positionId);

    @Query("SELECT e FROM Employee e WHERE e.hireDate <= :periodEnd AND (e.dismissalDate IS NULL OR e.dismissalDate >= :periodStart)")
    List<Employee> findEmployeesActiveInPeriod(@Param("periodStart") LocalDate periodStart, @Param("periodEnd") LocalDate periodEnd);
}
