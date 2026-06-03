package com.hrms.employee;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.security.JwtUtil;
import com.hrms.config.IntegrationTestBase;
import com.hrms.employee.domain.model.Position;
import com.hrms.employee.repository.PositionRepository;
import com.hrms.fixtures.EmployeeFixtures;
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

class PositionManagementIntegrationTest extends IntegrationTestBase {

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String hrToken;
    private String employeeToken;

    @BeforeEach
    void setUp() {
        positionRepository.deleteAll();

        User admin = UserFixtures.persistUser(
                userRepository, "admin_pos@test.com", "Admin123", Role.ADMIN, passwordEncoder);
        adminToken = "Bearer " + jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        User hr = UserFixtures.persistUser(
                userRepository, "hr_pos@test.com", "Hr1234567", Role.HR_MANAGER, passwordEncoder);
        hrToken = "Bearer " + jwtUtil.generateToken(hr.getId(), hr.getEmail(), hr.getRole());

        User employee = UserFixtures.persistUser(
                userRepository, "emp_pos@test.com", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        employeeToken = "Bearer " + jwtUtil.generateToken(employee.getId(), employee.getEmail(), employee.getRole());
    }

    @Test
    @DisplayName("AC1 — GET /api/v1/positions returns 200 with list (admin)")
    void ac1_listPositions_asAdmin_returns200() throws Exception {
        EmployeeFixtures.persistPosition(positionRepository, "Senior Developer");
        EmployeeFixtures.persistPosition(positionRepository, "Product Manager");

        mockMvc.perform(get("/api/v1/positions")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("AC1 — GET /api/v1/positions returns empty list when no positions exist")
    void ac1_listPositions_empty_returns200EmptyArray() throws Exception {
        mockMvc.perform(get("/api/v1/positions")
                        .header("Authorization", hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("AC2 — POST /api/v1/positions creates position and returns 201 (admin)")
    void ac2_createPosition_asAdmin_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/positions")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.positionRequestJson("Junior Developer")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.title").value("Junior Developer"))
                .andExpect(jsonPath("$.employeeCount").value(0));

        assertThat(positionRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC2 — POST /api/v1/positions creates position and returns 201 (HR Manager)")
    void ac2_createPosition_asHr_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/positions")
                        .header("Authorization", hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.positionRequestJson("QA Engineer")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("QA Engineer"));
    }

    @Test
    @DisplayName("AC2 — POST /api/v1/positions with blank title returns 400")
    void ac2_createPosition_blankTitle_returns400() throws Exception {
        String body = """
                { "title": "", "description": "desc" }
                """;

        mockMvc.perform(post("/api/v1/positions")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        assertThat(positionRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC3 — POST /api/v1/positions with duplicate title returns 409")
    void ac3_createPosition_duplicateTitle_returns409() throws Exception {
        EmployeeFixtures.persistPosition(positionRepository, "DevOps Engineer");

        mockMvc.perform(post("/api/v1/positions")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.positionRequestJson("DevOps Engineer")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Position title already exists"));

        assertThat(positionRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC3 — POST /api/v1/positions duplicate title is case-insensitive (409)")
    void ac3_createPosition_duplicateTitleCaseInsensitive_returns409() throws Exception {
        EmployeeFixtures.persistPosition(positionRepository, "DevOps Engineer");

        mockMvc.perform(post("/api/v1/positions")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.positionRequestJson("DEVOPS ENGINEER")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("AC4 — DELETE /api/v1/positions/{id} with no employees returns 204")
    void ac4_deletePosition_noEmployees_returns204() throws Exception {
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Intern");

        mockMvc.perform(delete("/api/v1/positions/" + pos.getId())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        assertThat(positionRepository.findById(pos.getId())).isEmpty();
    }

    @Test
    @DisplayName("AC4 — DELETE /api/v1/positions/{id} non-existent returns 404")
    void ac4_deletePosition_notFound_returns404() throws Exception {
        mockMvc.perform(delete("/api/v1/positions/00000000-0000-0000-0000-000000000000")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("AC5 — PUT /api/v1/positions/{id} updates title and description (200)")
    void ac5_updatePosition_returnsUpdated() throws Exception {
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Old Title");

        String body = EmployeeFixtures.positionRequestJson("New Title", "Updated description");

        mockMvc.perform(put("/api/v1/positions/" + pos.getId())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"))
                .andExpect(jsonPath("$.description").value("Updated description"));

        Position updated = positionRepository.findById(pos.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("New Title");
    }

    @Test
    @DisplayName("AC5 — PUT /api/v1/positions/{id} keep same title for same position succeeds (200)")
    void ac5_updatePosition_sameTitleSamePosition_returns200() throws Exception {
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Backend Developer");

        mockMvc.perform(put("/api/v1/positions/" + pos.getId())
                        .header("Authorization", hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.positionRequestJson("Backend Developer", "Updated desc")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Backend Developer"));
    }

    @Test
    @DisplayName("AC5 — PUT /api/v1/positions/{id} rename to existing title returns 409")
    void ac5_updatePosition_duplicateTitle_returns409() throws Exception {
        EmployeeFixtures.persistPosition(positionRepository, "Backend Developer");
        Position pos2 = EmployeeFixtures.persistPosition(positionRepository, "Frontend Developer");

        mockMvc.perform(put("/api/v1/positions/" + pos2.getId())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.positionRequestJson("Backend Developer")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("AC6 — POST /api/v1/positions without token returns 401")
    void ac6_createPosition_noToken_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/positions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.positionRequestJson("DevOps")))
                .andExpect(status().isUnauthorized());

        assertThat(positionRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC6 — POST /api/v1/positions as EMPLOYEE returns 403")
    void ac6_createPosition_asEmployee_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/positions")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.positionRequestJson("DevOps")))
                .andExpect(status().isForbidden());

        assertThat(positionRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC6 — DELETE /api/v1/positions/{id} as EMPLOYEE returns 403")
    void ac6_deletePosition_asEmployee_returns403() throws Exception {
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Designer");

        mockMvc.perform(delete("/api/v1/positions/" + pos.getId())
                        .header("Authorization", employeeToken))
                .andExpect(status().isForbidden());

        assertThat(positionRepository.findById(pos.getId())).isPresent();
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/positions/{id} non-existent returns 404")
    void ac6_getPosition_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/positions/00000000-0000-0000-0000-000000000001")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"));
    }
}
