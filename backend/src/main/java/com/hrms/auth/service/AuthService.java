package com.hrms.auth.service;

import com.hrms.auth.domain.model.LoginAttempt;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.exception.AccountLockedException;
import com.hrms.auth.exception.InvalidCredentialsException;
import com.hrms.auth.repository.LoginAttemptRepository;
import com.hrms.auth.repository.UserRepository;
import com.hrms.auth.security.JwtUtil;
import com.hrms.auth.service.dto.ChangePasswordRequest;
import com.hrms.auth.service.dto.LoginRequest;
import com.hrms.auth.service.dto.LoginResponse;
import com.hrms.auth.security.UserPrincipal;
import com.hrms.shared.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${app.security.max-failed-attempts}")
    private int maxFailedAttempts;

    @Value("${app.security.lockout-duration-minutes}")
    private int lockoutDurationMinutes;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String email = request.email().toLowerCase().trim();

        checkLockout(email);

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null || !user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            recordFailedAttempt(email);
            throw new InvalidCredentialsException();
        }

        resetFailedAttempts(email);

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole());
        log.info("Successful login for user: {}, role: {}", email, user.getRole());

        return new LoginResponse(
                token,
                "Bearer",
                jwtUtil.getExpirationMs() / 1000,
                new LoginResponse.UserInfo(user.getId(), user.getEmail(), user.getRole(), user.isMustChangePassword())
        );
    }

    @Transactional
    public void changePassword(UserPrincipal principal, ChangePasswordRequest request) {
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new EntityNotFoundException("Користувача не знайдено"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);
        log.info("Password changed for user: {}", user.getEmail());
    }

    private void checkLockout(String email) {
        loginAttemptRepository.findByEmail(email).ifPresent(attempt -> {
            if (attempt.getLockedUntil() != null && attempt.getLockedUntil().isAfter(LocalDateTime.now())) {
                throw new AccountLockedException(attempt.getLockedUntil());
            }
        });
    }

    private void recordFailedAttempt(String email) {
        LoginAttempt attempt = loginAttemptRepository.findByEmail(email)
                .orElseGet(() -> LoginAttempt.builder().email(email).build());

        attempt.setFailedCount(attempt.getFailedCount() + 1);
        attempt.setLastAttemptAt(LocalDateTime.now());

        if (attempt.getFailedCount() >= maxFailedAttempts) {
            attempt.setLockedUntil(LocalDateTime.now().plusMinutes(lockoutDurationMinutes));
            log.warn("Account locked for email: {} until {}", email, attempt.getLockedUntil());
        }

        loginAttemptRepository.save(attempt);
    }

    private void resetFailedAttempts(String email) {
        loginAttemptRepository.findByEmail(email).ifPresent(attempt -> {
            attempt.setFailedCount(0);
            attempt.setLockedUntil(null);
            loginAttemptRepository.save(attempt);
        });
    }
}
