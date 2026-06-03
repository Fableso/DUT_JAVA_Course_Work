package com.hrms.auth.repository;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleAndActive(Role role, boolean active);

    List<User> findByActive(boolean active);
}
