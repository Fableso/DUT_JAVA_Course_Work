package com.hrms.auth.security;

import com.hrms.auth.domain.model.Role;
import lombok.Getter;

import java.util.UUID;

@Getter
public class UserPrincipal {

    private final UUID id;
    private final String email;
    private final Role role;

    public UserPrincipal(UUID id, String email, Role role) {
        this.id = id;
        this.email = email;
        this.role = role;
    }
}
