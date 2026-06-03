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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserManagementIntegrationTest extends IntegrationTestBase {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private String adminToken;
    private String hrToken;

    @BeforeEach
    void setUp() {
        User admin = UserFixtures.persistUser(
                userRepository, "admin@test.com", "Admin123", Role.ADMIN, passwordEncoder);
        adminToken = "Bearer " + jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        User hr = UserFixtures.persistUser(
                userRepository, "hr@test.com", "Password1", Role.HR_MANAGER, passwordEncoder);
        hrToken = "Bearer " + jwtUtil.generateToken(hr.getId(), hr.getEmail(), hr.getRole());
    }

    @Test
    @DisplayName("AC1+AC3 — POST /api/v1/users creates user with mustChangePassword=true")
    void ac1_ac3_createUser_returnsCreatedWithMustChangePassword() throws Exception {
        var body = """
                {
                  "email": "newuser@company.com",
                  "temporaryPassword": "TempPass1",
                  "role": "EMPLOYEE"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").value("newuser@company.com"))
                .andExpect(jsonPath("$.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.mustChangePassword").value(true));

        assertThat(userRepository.findByEmail("newuser@company.com")).isPresent();
        assertThat(userRepository.count()).isGreaterThanOrEqualTo(3); 
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/users with duplicate email returns 409")
    void ac1_duplicateEmail_returns409() throws Exception {
        var body = """
                {
                  "email": "hr@test.com",
                  "temporaryPassword": "TempPass1",
                  "role": "EMPLOYEE"
                }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("Authorization", adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Email already exists"));
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/users with missing fields returns 400")
    void ac1_missingFields_returns400() throws Exception {
        var body = """
                { "email": "" }
                """;

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("Authorization", adminToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    @DisplayName("AC4 — DELETE /api/v1/users/{id} deactivates user → user cannot log in")
    void ac4_deactivateUser_userCannotLogin() throws Exception {
        User employee = UserFixtures.persistUser(
                userRepository, "emp@test.com", "Password1", Role.EMPLOYEE, passwordEncoder);

        mockMvc.perform(delete("/api/v1/users/" + employee.getId())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        User deactivated = userRepository.findById(employee.getId()).orElseThrow();
        assertThat(deactivated.isActive()).isFalse();

        var loginBody = """
                { "email": "emp@test.com", "password": "Password1" }
                """;
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC4 — Non-admin cannot deactivate users, returns 403")
    void ac4_nonAdmin_cannotDeactivate_returns403() throws Exception {
        User employee = UserFixtures.persistUser(
                userRepository, "emp@test.com", "Password1", Role.EMPLOYEE, passwordEncoder);

        mockMvc.perform(delete("/api/v1/users/" + employee.getId())
                        .header("Authorization", hrToken))
                .andExpect(status().isForbidden());

        assertThat(userRepository.findById(employee.getId()).orElseThrow().isActive()).isTrue();
    }

    @Test
    @DisplayName("AC5 — PATCH /api/v1/users/{id}/role updates user role")
    void ac5_updateRole_returnsUpdatedUser() throws Exception {
        User employee = UserFixtures.persistUser(
                userRepository, "emp@test.com", "Password1", Role.EMPLOYEE, passwordEncoder);

        mockMvc.perform(patch("/api/v1/users/" + employee.getId() + "/role")
                        .param("role", "DEPT_MANAGER")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("DEPT_MANAGER"));

        User updated = userRepository.findById(employee.getId()).orElseThrow();
        assertThat(updated.getRole()).isEqualTo(Role.DEPT_MANAGER);
    }

    @Test
    @DisplayName("AC5 — Update role for non-existent user returns 404")
    void ac5_updateRole_notFound_returns404() throws Exception {
        mockMvc.perform(patch("/api/v1/users/00000000-0000-0000-0000-000000000099/role")
                        .param("role", "EMPLOYEE")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/users returns all users for admin")
    void ac6_getUsers_adminSeesAll() throws Exception {
        UserFixtures.persistUser(userRepository, "emp@test.com", "Password1", Role.EMPLOYEE, passwordEncoder);

        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)));
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/users?role=EMPLOYEE filters by role")
    void ac6_getUsers_filteredByRole() throws Exception {
        UserFixtures.persistUser(userRepository, "emp1@test.com", "Password1", Role.EMPLOYEE, passwordEncoder);
        UserFixtures.persistUser(userRepository, "emp2@test.com", "Password1", Role.EMPLOYEE, passwordEncoder);

        mockMvc.perform(get("/api/v1/users")
                        .param("role", "EMPLOYEE")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].role", org.hamcrest.Matchers.everyItem(
                        org.hamcrest.Matchers.is("EMPLOYEE"))));
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/users?active=false returns only inactive users")
    void ac6_getUsers_filteredByActive() throws Exception {
        UserFixtures.persistInactiveUser(userRepository, Role.EMPLOYEE, passwordEncoder);

        mockMvc.perform(get("/api/v1/users")
                        .param("active", "false")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].active", org.hamcrest.Matchers.everyItem(
                        org.hamcrest.Matchers.is(false))));
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/users without token returns 401")
    void ac6_getUsers_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isUnauthorized());
    }
}
