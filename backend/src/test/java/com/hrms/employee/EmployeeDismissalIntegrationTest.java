package com.hrms.employee;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.repository.UserRepository;
import com.hrms.auth.security.JwtUtil;
import com.hrms.config.IntegrationTestBase;
import com.hrms.employee.domain.model.Department;
import com.hrms.employee.domain.model.Employee;
import com.hrms.employee.domain.model.EmploymentType;
import com.hrms.employee.domain.model.Position;
import com.hrms.employee.repository.DepartmentRepository;
import com.hrms.employee.repository.EmployeeChangeHistoryRepository;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.employee.repository.PositionRepository;
import com.hrms.fixtures.EmployeeFixtures;
import com.hrms.fixtures.UserFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmployeeDismissalIntegrationTest extends IntegrationTestBase {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private EmployeeChangeHistoryRepository historyRepository;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String hrToken;
    private String employeeToken;
    private String deptManagerToken;

    private String employeeId;
    private User linkedUser;

    @BeforeEach
    void setUp() {
        historyRepository.deleteAll();
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
        positionRepository.deleteAll();

        User admin = UserFixtures.persistUser(userRepository, "admin_dis@test.com", "Admin123", Role.ADMIN, passwordEncoder);
        adminToken = "Bearer " + jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        User hr = UserFixtures.persistUser(userRepository, "hr_dis@test.com", "Hr12345", Role.HR_MANAGER, passwordEncoder);
        hrToken = "Bearer " + jwtUtil.generateToken(hr.getId(), hr.getEmail(), hr.getRole());

        User deptMgr = UserFixtures.persistUser(userRepository, "dm_dis@test.com", "Dm12345", Role.DEPT_MANAGER, passwordEncoder);
        deptManagerToken = "Bearer " + jwtUtil.generateToken(deptMgr.getId(), deptMgr.getEmail(), deptMgr.getRole());

        linkedUser = UserFixtures.persistUser(userRepository, "emp_dis@test.com", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        employeeToken = "Bearer " + jwtUtil.generateToken(linkedUser.getId(), linkedUser.getEmail(), linkedUser.getRole());

        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Developer");

        Employee emp = Employee.builder()
                .employeeNumber("EMP-00001")
                .firstName("Іван")
                .lastName("Петренко")
                .email("emp_dis@test.com")
                .phone("+380671234567")
                .taxId("1234567890")
                .passportNumber("AA123456")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender("MALE")
                .departmentId(dept.getId())
                .positionId(pos.getId())
                .userId(linkedUser.getId())
                .hireDate(LocalDate.now().minusMonths(6))
                .employmentType(EmploymentType.FULL_TIME)
                .salary(BigDecimal.valueOf(50000))
                .active(true)
                .build();
        emp = employeeRepository.save(emp);
        employeeId = emp.getId().toString();
    }

    private String dismissBody(String date, String reason) {
        return """
                { "dismissalDate": "%s", "reason": "%s" }
                """.formatted(date, reason);
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/employees/{id}/dismiss as ADMIN returns 200 with active=false")
    void ac1_dismiss_asAdmin_returns200() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Скорочення штату")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.dismissalDate").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$.dismissalReason").value("Скорочення штату"));
    }

    @Test
    @DisplayName("AC1 — POST /api/v1/employees/{id}/dismiss as HR_MANAGER returns 200")
    void ac1_dismiss_asHr_returns200() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Власне бажання")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    @DisplayName("AC2 — After dismiss employee.active=false and linked user.active=false")
    void ac2_dismiss_deactivatesEmployeeAndUser() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Закінчення контракту")))
                .andExpect(status().isOk());

        Employee emp = employeeRepository.findById(java.util.UUID.fromString(employeeId)).orElseThrow();
        assertThat(emp.isActive()).isFalse();
        assertThat(emp.getDismissalReason()).isEqualTo("Закінчення контракту");

        User user = userRepository.findById(linkedUser.getId()).orElseThrow();
        assertThat(user.isActive()).isFalse();
    }

    @Test
    @DisplayName("AC3 — dismissalDate before hireDate returns 400")
    void ac3_dismiss_dateBeforeHireDate_returns400() throws Exception {
        String pastDate = LocalDate.now().minusYears(1).toString();
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(pastDate, "Тест дати")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC3 — dismissalDate more than 30 days in future returns 400")
    void ac3_dismiss_dateTooFarInFuture_returns400() throws Exception {
        String futureDate = LocalDate.now().plusDays(31).toString();
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(futureDate, "Тест майбутньої дати")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC3 — dismissalDate exactly today is valid")
    void ac3_dismiss_dateToday_isValid() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Дата сьогодні")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("AC4 — blank reason returns 400")
    void ac4_dismiss_blankReason_returns400() throws Exception {
        String body = """
                { "dismissalDate": "%s", "reason": "" }
                """.formatted(LocalDate.now());
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    @DisplayName("AC4 — reason shorter than 5 chars returns 400")
    void ac4_dismiss_shortReason_returns400() throws Exception {
        String body = """
                { "dismissalDate": "%s", "reason": "AB" }
                """.formatted(LocalDate.now());
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC5 — Dismiss creates change history entry with fieldName=status")
    void ac5_dismiss_recordsHistory() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Скорочення відділу")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employees/" + employeeId + "/history")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fieldName").value("status"))
                .andExpect(jsonPath("$[0].oldValue").value("active"))
                .andExpect(jsonPath("$[0].newValue").value("dismissed"))
                .andExpect(jsonPath("$[0].newLabel").value("Скорочення відділу"));

        assertThat(historyRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC6 — GET /employees by default returns only active employees")
    void ac6_getEmployees_defaultExcludesInactive() throws Exception {

        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Тест фільтрації")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employees")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("AC6 — GET /employees?includeInactive=true returns dismissed employees (ADMIN)")
    void ac6_getEmployees_includeInactive_showsDismissed() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Тест включення")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employees?includeInactive=true")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].active").value(false));
    }

    @Test
    @DisplayName("AC6 — DEPT_MANAGER with includeInactive=true still gets only active (role check)")
    void ac6_getEmployees_deptManagerCannotSeeInactive() throws Exception {

        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Тест ролі")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employees?includeInactive=true")
                        .header("Authorization", deptManagerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("AC7 — POST dismiss as EMPLOYEE returns 403")
    void ac7_dismiss_asEmployee_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Тест ролі")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC7 — POST dismiss as DEPT_MANAGER returns 403")
    void ac7_dismiss_asDeptManager_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", deptManagerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Тест ролі")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC7 — POST dismiss without token returns 401")
    void ac7_dismiss_unauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Тест авторизації")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC8 — Dismissing already-dismissed employee returns 409 Conflict")
    void ac8_dismiss_alreadyDismissed_returns409() throws Exception {

        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Перше звільнення")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/employees/" + employeeId + "/dismiss")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dismissBody(LocalDate.now().toString(), "Повторне звільнення")))
                .andExpect(status().isConflict());
    }
}
