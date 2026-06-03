package com.hrms.fixtures;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

public class UserFixtures {

    public static final String DEFAULT_PASSWORD = "Password1";

    public static User buildUser(Role role, PasswordEncoder encoder) {
        return User.builder()
                .email(role.name().toLowerCase() + "@test.com")
                .passwordHash(encoder.encode(DEFAULT_PASSWORD))
                .role(role)
                .active(true)
                .mustChangePassword(false)
                .build();
    }

    public static User buildUser(String email, String rawPassword, Role role, PasswordEncoder encoder) {
        return User.builder()
                .email(email)
                .passwordHash(encoder.encode(rawPassword))
                .role(role)
                .active(true)
                .mustChangePassword(false)
                .build();
    }

    public static User persistUser(UserRepository repo, Role role, PasswordEncoder encoder) {
        return repo.save(buildUser(role, encoder));
    }

    public static User persistUser(UserRepository repo, String email,
                                   String rawPassword, Role role, PasswordEncoder encoder) {
        return repo.save(buildUser(email, rawPassword, role, encoder));
    }

    public static User persistInactiveUser(UserRepository repo, Role role, PasswordEncoder encoder) {
        User user = buildUser(role, encoder);
        user.setActive(false);
        return repo.save(user);
    }
}
