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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RbacIntegrationTest extends IntegrationTestBase {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private Map<Role, String> tokens;

    @BeforeEach
    void setUp() {
        tokens = Map.of(
                Role.ADMIN,        bearerToken(Role.ADMIN),
                Role.HR_MANAGER,   bearerToken(Role.HR_MANAGER),
                Role.EMPLOYEE,     bearerToken(Role.EMPLOYEE),
                Role.DEPT_MANAGER, bearerToken(Role.DEPT_MANAGER),
                Role.ACCOUNTANT,   bearerToken(Role.ACCOUNTANT)
        );
    }

    @Test
    @DisplayName("AC2 — ADMIN can GET /api/v1/users (200)")
    void ac2_admin_canAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", tokens.get(Role.ADMIN)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("AC1 — HR_MANAGER cannot GET /api/v1/users (403)")
    void ac1_hrManager_cannotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", tokens.get(Role.HR_MANAGER)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC3 — EMPLOYEE cannot GET /api/v1/users (403)")
    void ac3_employee_cannotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", tokens.get(Role.EMPLOYEE)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC4 — DEPT_MANAGER cannot GET /api/v1/users (403)")
    void ac4_deptManager_cannotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", tokens.get(Role.DEPT_MANAGER)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC5 — ACCOUNTANT cannot GET /api/v1/users (403)")
    void ac5_accountant_cannotAccessUserManagement() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", tokens.get(Role.ACCOUNTANT)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC6 — Request without token to protected endpoint returns 401")
    void ac6_noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC6 — Request with expired/invalid token returns 401")
    void ac6_invalidToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC6 — Request with valid token but insufficient role returns 403")
    void ac6_insufficientRole_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", tokens.get(Role.EMPLOYEE)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC1–AC5 — All roles can POST /api/v1/auth/logout (authenticated endpoint)")
    void allRoles_canAccessAuthenticatedEndpoints() throws Exception {
        for (Role role : Role.values()) {
            mockMvc.perform(post("/api/v1/auth/logout")
                            .header("Authorization", tokens.get(role)))
                    .andExpect(status().isNoContent());
        }
    }

    @Test
    @DisplayName("AC1–AC5 — POST /api/v1/auth/login is publicly accessible (no token required)")
    void loginEndpoint_isPublic() throws Exception {
        var body = """
                { "email": "someone@test.com", "password": "whatever" }
                """;

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized()); 
    }

    private String bearerToken(Role role) {
        User user = UserFixtures.persistUser(userRepository, role, passwordEncoder);
        return "Bearer " + jwtUtil.generateToken(user.getId(), user.getEmail(), role);
    }
}
