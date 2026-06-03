package com.hrms.employee;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.security.JwtUtil;
import com.hrms.config.IntegrationTestBase;
import com.hrms.employee.domain.model.Department;
import com.hrms.employee.repository.DepartmentRepository;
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

class DepartmentManagementIntegrationTest extends IntegrationTestBase {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String hrToken;
    private String employeeToken;

    @BeforeEach
    void setUp() {
        departmentRepository.deleteAll();

        User admin = UserFixtures.persistUser(
                userRepository, "admin_dept@test.com", "Admin123", Role.ADMIN, passwordEncoder);
        adminToken = "Bearer " + jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        User hr = UserFixtures.persistUser(
                userRepository, "hr_dept@test.com", "Hr1234567", Role.HR_MANAGER, passwordEncoder);
        hrToken = "Bearer " + jwtUtil.generateToken(hr.getId(), hr.getEmail(), hr.getRole());

        User employee = UserFixtures.persistUser(
                userRepository, "emp_dept@test.com", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        employeeToken = "Bearer " + jwtUtil.generateToken(employee.getId(), employee.getEmail(), employee.getRole());
    }

    @Test
    @DisplayName("AC1 — GET /api/v1/departments returns 200 with list (admin)")
    void ac1_listDepartments_asAdmin_returns200() throws Exception {
        EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        EmployeeFixtures.persistDepartment(departmentRepository, "Marketing");

        mockMvc.perform(get("/api/v1/departments")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("AC1 — GET /api/v1/departments returns 200 with list (HR Manager)")
    void ac1_listDepartments_asHr_returns200() throws Exception {
        EmployeeFixtures.persistDepartment(departmentRepository, "HR Dept");

        mockMvc.perform(get("/api/v1/departments")
                        .header("Authorization", hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("AC1 — GET /api/v1/departments returns empty list when no departments exist")
    void ac1_listDepartments_empty_returns200EmptyArray() throws Exception {
        mockMvc.perform(get("/api/v1/departments")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("AC2 — POST /api/v1/departments creates department and returns 201 (admin)")
    void ac2_createDepartment_asAdmin_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.departmentRequestJson("Engineering")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Engineering"))
                .andExpect(jsonPath("$.description").value("Test description"))
                .andExpect(jsonPath("$.employeeCount").value(0));

        assertThat(departmentRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC2 — POST /api/v1/departments creates department and returns 201 (HR Manager)")
    void ac2_createDepartment_asHr_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.departmentRequestJson("Sales")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Sales"));
    }

    @Test
    @DisplayName("AC2 — POST /api/v1/departments with blank name returns 400")
    void ac2_createDepartment_blankName_returns400() throws Exception {
        String body = """
                { "name": "", "description": "desc" }
                """;

        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        assertThat(departmentRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC3 — POST /api/v1/departments with duplicate name returns 409")
    void ac3_createDepartment_duplicateName_returns409() throws Exception {
        EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");

        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.departmentRequestJson("Engineering")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Department name already exists"));

        assertThat(departmentRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC3 — POST /api/v1/departments duplicate name is case-insensitive (409)")
    void ac3_createDepartment_duplicateNameCaseInsensitive_returns409() throws Exception {
        EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");

        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.departmentRequestJson("ENGINEERING")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("AC4 — DELETE /api/v1/departments/{id} with no employees returns 204")
    void ac4_deleteDepartment_noEmployees_returns204() throws Exception {
        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "QA");

        mockMvc.perform(delete("/api/v1/departments/" + dept.getId())
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());

        assertThat(departmentRepository.findById(dept.getId())).isEmpty();
    }

    @Test
    @DisplayName("AC4 — DELETE /api/v1/departments/{id} non-existent returns 404")
    void ac4_deleteDepartment_notFound_returns404() throws Exception {
        mockMvc.perform(delete("/api/v1/departments/00000000-0000-0000-0000-000000000000")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("AC5 — PUT /api/v1/departments/{id} updates name and description (200)")
    void ac5_updateDepartment_returnsUpdated() throws Exception {
        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Old Name");

        String body = EmployeeFixtures.departmentRequestJson("New Name", "Updated description");

        mockMvc.perform(put("/api/v1/departments/" + dept.getId())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.description").value("Updated description"));

        Department updated = departmentRepository.findById(dept.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("New Name");
    }

    @Test
    @DisplayName("AC5 — PUT /api/v1/departments/{id} with same name for same dept succeeds (200)")
    void ac5_updateDepartment_sameNameSameDept_returns200() throws Exception {
        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");

        String body = EmployeeFixtures.departmentRequestJson("Engineering", "Different description");

        mockMvc.perform(put("/api/v1/departments/" + dept.getId())
                        .header("Authorization", hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Engineering"));
    }

    @Test
    @DisplayName("AC5 — PUT /api/v1/departments/{id} rename to existing name returns 409")
    void ac5_updateDepartment_duplicateName_returns409() throws Exception {
        EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        Department dept2 = EmployeeFixtures.persistDepartment(departmentRepository, "Marketing");

        mockMvc.perform(put("/api/v1/departments/" + dept2.getId())
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.departmentRequestJson("Engineering")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("AC6 — POST /api/v1/departments without token returns 401")
    void ac6_createDepartment_noToken_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.departmentRequestJson("Finance")))
                .andExpect(status().isUnauthorized());

        assertThat(departmentRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC6 — POST /api/v1/departments as EMPLOYEE returns 403")
    void ac6_createDepartment_asEmployee_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/departments")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EmployeeFixtures.departmentRequestJson("Finance")))
                .andExpect(status().isForbidden());

        assertThat(departmentRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC6 — DELETE /api/v1/departments/{id} as EMPLOYEE returns 403")
    void ac6_deleteDepartment_asEmployee_returns403() throws Exception {
        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "HR");

        mockMvc.perform(delete("/api/v1/departments/" + dept.getId())
                        .header("Authorization", employeeToken))
                .andExpect(status().isForbidden());

        assertThat(departmentRepository.findById(dept.getId())).isPresent();
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/departments/{id} non-existent returns 404")
    void ac6_getDepartment_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/departments/00000000-0000-0000-0000-000000000001")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not found"));
    }
}
