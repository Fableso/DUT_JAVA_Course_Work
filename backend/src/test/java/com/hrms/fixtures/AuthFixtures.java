package com.hrms.fixtures;

import com.hrms.auth.domain.model.LoginAttempt;
import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.repository.LoginAttemptRepository;
import com.hrms.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AuthFixtures {

    public static final String DEFAULT_PASSWORD      = "Password1";
    public static final String DEFAULT_PASSWORD_HASH = ""; 

    public static User buildUser(Role role, PasswordEncoder encoder) {
        return User.builder()
                .email(role.name().toLowerCase() + "@hrms.test")
                .passwordHash(encoder.encode(DEFAULT_PASSWORD))
                .role(role)
                .active(true)
                .mustChangePassword(false)
                .build();
    }

    public static User saveUser(Role role, PasswordEncoder encoder, UserRepository repo) {
        return repo.save(buildUser(role, encoder));
    }

    public static LoginAttempt buildLockedAttempt(String email, int maxAttempts, int lockoutMinutes) {
        return LoginAttempt.builder()
                .email(email)
                .failedCount(maxAttempts)
                .lockedUntil(LocalDateTime.now().plusMinutes(lockoutMinutes))
                .lastAttemptAt(LocalDateTime.now())
                .build();
    }

    public static LoginAttempt buildFailedAttempts(String email, int count) {
        return LoginAttempt.builder()
                .email(email)
                .failedCount(count)
                .lockedUntil(null)
                .lastAttemptAt(LocalDateTime.now())
                .build();
    }

    public static String loginJson(String email, String password) {
        return """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, password);
    }

    public static String createUserJson(String email, String password, Role role) {
        return """
                {
                  "email": "%s",
                  "temporaryPassword": "%s",
                  "role": "%s"
                }
                """.formatted(email, password, role.name());
    }
}
