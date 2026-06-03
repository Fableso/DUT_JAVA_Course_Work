package com.hrms.auth.service;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.exception.EmailAlreadyExistsException;
import com.hrms.auth.repository.UserRepository;
import com.hrms.auth.service.dto.CreateUserRequest;
import com.hrms.auth.service.dto.UserResponse;
import com.hrms.auth.service.mapper.UserMapper;
import com.hrms.shared.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email().toLowerCase())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        User user = User.builder()
                .email(request.email().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.temporaryPassword()))
                .role(request.role())
                .active(true)
                .mustChangePassword(true)
                .build();

        User saved = userRepository.save(user);
        log.info("Created user: {}, role: {}", saved.getEmail(), saved.getRole());

        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(Role role, Boolean active) {
        if (role != null && active != null) {
            return userRepository.findByRoleAndActive(role, active)
                    .stream().map(userMapper::toResponse).toList();
        } else if (active != null) {
            return userRepository.findByActive(active)
                    .stream().map(userMapper::toResponse).toList();
        }
        return userRepository.findAll().stream().map(userMapper::toResponse).toList();
    }

    @Transactional
    public UserResponse updateRole(UUID userId, Role newRole) {
        User user = findActiveUser(userId);
        user.setRole(newRole);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void deactivateUser(UUID userId) {
        User user = findActiveUser(userId);
        user.setActive(false);
        userRepository.save(user);
        log.info("Deactivated user: {}", user.getEmail());
    }

    @Transactional
    public void activateUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Користувача не знайдено"));
        user.setActive(true);
        userRepository.save(user);
    }

    private User findActiveUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Користувача не знайдено"));
    }
}
