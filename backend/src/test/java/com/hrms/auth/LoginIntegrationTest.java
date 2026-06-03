package com.hrms.auth;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.security.JwtUtil;
import com.hrms.config.IntegrationTestBase;
import com.hrms.fixtures.UserFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LoginIntegrationTest extends IntegrationTestBase {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private User hrUser;

    @BeforeEach
    void setUp() {
        hrUser = UserFixtures.persistUser(
                userRepository, "hr@test.com", "Password1", Role.HR_MANAGER, passwordEncoder);
    }

    @Test
    @DisplayName("AC1+AC2 — POST /api/v1/auth/login with valid credentials returns 200 and JWT")
    void ac1_ac2_validCredentials_returnsJwtAndUserInfo() throws Exception {
        var body = """
                { "email": "hr@test.com", "password": "Password1" }
                """;

        var result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(28800))
                .andExpect(jsonPath("$.user.email").value("hr@test.com"))
                .andExpect(jsonPath("$.user.role").value("HR_MANAGER"))
                .andExpect(jsonPath("$.user.mustChangePassword").value(false))
                .andReturn();

        String json = result.getResponse().getContentAsString();
        String token = objectMapper.readTree(json).get("accessToken").asText();
        assertThat(jwtUtil.isTokenValid(token)).isTrue();
        assertThat(jwtUtil.extractEmail(token)).isEqualTo("hr@test.com");
        assertThat(jwtUtil.extractRole(token)).isEqualTo(Role.HR_MANAGER);
    }

    @Test
    @DisplayName("AC2 — Login email is case-insensitive")
    void ac2_loginEmailIsCaseInsensitive() throws Exception {
        var body = """
                { "email": "HR@TEST.COM", "password": "Password1" }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("hr@test.com"));
    }

    @Test
    @DisplayName("AC3 — POST /api/v1/auth/login with wrong password returns 401")
    void ac3_wrongPassword_returns401() throws Exception {
        var body = """
                { "email": "hr@test.com", "password": "WrongPass" }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Невірний email або пароль"));
    }

    @Test
    @DisplayName("AC3 — POST /api/v1/auth/login with non-existent email returns 401")
    void ac3_nonExistentEmail_returns401() throws Exception {
        var body = """
                { "email": "nobody@test.com", "password": "Password1" }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Невірний email або пароль"));
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/auth/login with blank email returns 400")
    void ac1_blankEmail_returns400() throws Exception {
        var body = """
                { "email": "", "password": "Password1" }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/auth/login with invalid email format returns 400")
    void ac1_invalidEmailFormat_returns400() throws Exception {
        var body = """
                { "email": "not-an-email", "password": "Password1" }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC4 — After 5 failed login attempts account is locked, returns 423")
    void ac4_fiveFailedAttempts_accountLocked() throws Exception {
        var badBody = """
                { "email": "hr@test.com", "password": "WrongPass" }
                """;

        for (int i = 0; i < 4; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(badBody))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badBody))
                .andExpect(status().isUnauthorized()); 

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badBody))
                .andExpect(status().is(423))
                .andExpect(jsonPath("$.title").value("Account locked"))
                .andExpect(jsonPath("$.lockedUntil").isNotEmpty());

        var attempt = loginAttemptRepository.findByEmail("hr@test.com");
        assertThat(attempt).isPresent();
        assertThat(attempt.get().getLockedUntil()).isNotNull();
    }

    @Test
    @DisplayName("AC4 — Correct password after lockout still returns 423")
    void ac4_correctPasswordAfterLockout_still423() throws Exception {
        var badBody = """
                { "email": "hr@test.com", "password": "WrongPass" }
                """;
        var goodBody = """
                { "email": "hr@test.com", "password": "Password1" }
                """;

        for (int i = 0; i < 6; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(badBody))
                    .andReturn();
        }

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(goodBody))
                .andExpect(status().is(423));
    }

    @Test
    @DisplayName("AC5 — Deactivated user cannot log in, returns 401")
    void ac5_deactivatedUser_returns401() throws Exception {
        UserFixtures.persistInactiveUser(userRepository, Role.EMPLOYEE, passwordEncoder);

        var body = """
                { "email": "employee@test.com", "password": "Password1" }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/auth/change-password with valid token returns 204")
    void ac1_changePassword_authenticated_returns204() throws Exception {
        String token = jwtUtil.generateToken(hrUser.getId(), hrUser.getEmail(), hrUser.getRole());

        var body = """
                { "currentPassword": "Password1", "newPassword": "NewPass123" }
                """;

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        User updated = userRepository.findByEmail("hr@test.com").orElseThrow();
        assertThat(updated.isMustChangePassword()).isFalse();
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/auth/change-password without token returns 401")
    void ac1_changePassword_unauthenticated_returns401() throws Exception {
        var body = """
                { "currentPassword": "Password1", "newPassword": "NewPass123" }
                """;

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/auth/change-password with short new password returns 400")
    void ac1_changePassword_shortPassword_returns400() throws Exception {
        String token = jwtUtil.generateToken(hrUser.getId(), hrUser.getEmail(), hrUser.getRole());

        var body = """
                { "currentPassword": "Password1", "newPassword": "short" }
                """;

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }
}
