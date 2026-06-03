package com.hrms.employee.repository;

import com.hrms.employee.domain.model.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PositionRepository extends JpaRepository<Position, UUID> {

    boolean existsByTitleIgnoreCase(String title);

    Optional<Position> findByTitleIgnoreCase(String title);
}
