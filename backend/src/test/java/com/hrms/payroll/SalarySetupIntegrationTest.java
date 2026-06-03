package com.hrms.payroll;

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
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.employee.repository.PositionRepository;
import com.hrms.fixtures.EmployeeFixtures;
import com.hrms.fixtures.UserFixtures;
import com.hrms.payroll.repository.SalaryRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SalarySetupIntegrationTest extends IntegrationTestBase {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private SalaryRecordRepository salaryRecordRepository;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String hrToken;
    private String accountantToken;
    private String employeeToken;
    private String activeEmployeeId;
    private String inactiveEmployeeId;

    @BeforeEach
    void setUp() {
        salaryRecordRepository.deleteAll();
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
        positionRepository.deleteAll();

        User admin = UserFixtures.persistUser(userRepository, "admin_salary@test.com", "Admin123", Role.ADMIN, passwordEncoder);
        adminToken = "Bearer " + jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        User hr = UserFixtures.persistUser(userRepository, "hr_salary@test.com", "Hr12345", Role.HR_MANAGER, passwordEncoder);
        hrToken = "Bearer " + jwtUtil.generateToken(hr.getId(), hr.getEmail(), hr.getRole());

        User accountant = UserFixtures.persistUser(userRepository, "accountant_salary@test.com", "Acc12345", Role.ACCOUNTANT, passwordEncoder);
        accountantToken = "Bearer " + jwtUtil.generateToken(accountant.getId(), accountant.getEmail(), accountant.getRole());

        User empUser = UserFixtures.persistUser(userRepository, "employee_salary@test.com", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        employeeToken = "Bearer " + jwtUtil.generateToken(empUser.getId(), empUser.getEmail(), empUser.getRole());

        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Finance");
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Analyst");

        Employee active = Employee.builder()
                .employeeNumber("EMP-SAL01")
                .firstName("Alice")
                .lastName("Smith")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .email("alice.smith@company.com")
                .phone("+380671234501")
                .taxId("1234567890")
                .passportNumber("AB123456")
                .departmentId(dept.getId())
                .positionId(pos.getId())
                .userId(empUser.getId())
                .hireDate(LocalDate.now())
                .employmentType(EmploymentType.FULL_TIME)
                .active(true)
                .build();
        active = employeeRepository.save(active);
        activeEmployeeId = active.getId().toString();

        Employee inactive = Employee.builder()
                .employeeNumber("EMP-SAL02")
                .firstName("Bob")
                .lastName("Jones")
                .dateOfBirth(LocalDate.of(1985, 6, 15))
                .email("bob.jones@company.com")
                .phone("+380671234502")
                .taxId("0987654321")
                .passportNumber("CD654321")
                .departmentId(dept.getId())
                .positionId(pos.getId())
                .hireDate(LocalDate.now().minusYears(2))
                .employmentType(EmploymentType.FULL_TIME)
                .active(false)
                .dismissalDate(LocalDate.now().minusMonths(1))
                .dismissalReason("Resigned")
                .build();
        inactive = employeeRepository.save(inactive);
        inactiveEmployeeId = inactive.getId().toString();
    }

    @Test
    @DisplayName("AC1 — ADMIN can set salary for active employee, returns 201 with record")
    void ac1_setSalary_asAdmin_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "amount": 5000.00,
                                  "effectiveDate": "2025-01-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.amount").value(5000.00))
                .andExpect(jsonPath("$.effectiveDate").value("2025-01-01"))
                .andExpect(jsonPath("$.changedByEmail").value("admin_salary@test.com"));

        assertThat(salaryRecordRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC1 — HR_MANAGER can set salary for active employee, returns 201")
    void ac1_setSalary_asHr_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 4500.00, \"effectiveDate\": \"2025-01-01\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("AC1 — ACCOUNTANT can set salary for active employee, returns 201")
    void ac1_setSalary_asAccountant_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", accountantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 4000.00, \"effectiveDate\": \"2025-01-01\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("AC2 — History record contains amount, effectiveDate, changedByEmail")
    void ac2_setSalary_historyRecordIsCreated() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 6000.00, \"effectiveDate\": \"2025-03-01\"}"))
                .andExpect(status().isCreated());

        var records = salaryRecordRepository.findByEmployeeIdOrderByEffectiveDateDescCreatedAtDesc(
                java.util.UUID.fromString(activeEmployeeId));
        assertThat(records).hasSize(1);
        assertThat(records.get(0).getAmount()).isEqualByComparingTo(BigDecimal.valueOf(6000.00));
        assertThat(records.get(0).getEffectiveDate()).isEqualTo(LocalDate.of(2025, 3, 1));
    }

    @Test
    @DisplayName("AC3 — When effectiveDate omitted, defaults to first of next month")
    void ac3_setSalary_noEffectiveDate_defaultsToFirstOfNextMonth() throws Exception {
        LocalDate expectedDefault = LocalDate.now().withDayOfMonth(1).plusMonths(1);
        String expectedDateStr = expectedDefault.format(DateTimeFormatter.ISO_LOCAL_DATE);

        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 7000.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.effectiveDate").value(expectedDateStr));
    }

    @Test
    @DisplayName("AC4 — GET /salary returns currentAmount and history for ADMIN")
    void ac4_getSalary_asAdmin_returnsCurrentAndHistory() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 5000.00, \"effectiveDate\": \"2024-01-01\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(activeEmployeeId))
                .andExpect(jsonPath("$.currentAmount").value(5000.00))
                .andExpect(jsonPath("$.history").isArray())
                .andExpect(jsonPath("$.history", hasSize(1)))
                .andExpect(jsonPath("$.history[0].changedByEmail").value("admin_salary@test.com"));
    }

    @Test
    @DisplayName("AC4 — GET /salary returns data for ACCOUNTANT")
    void ac4_getSalary_asAccountant_returns200() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", accountantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 3500.00, \"effectiveDate\": \"2024-01-01\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", accountantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentAmount").value(3500.00));
    }

    @Test
    @DisplayName("AC5 — EMPLOYEE calling GET /employees/{id} receives salary=null")
    void ac5_getEmployee_asEmployee_salaryIsNull() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 8000.00, \"effectiveDate\": \"2024-01-01\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/employees/" + activeEmployeeId)
                        .header("Authorization", employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salary").doesNotExist());
    }

    @Test
    @DisplayName("Error — Setting salary on inactive employee returns 409")
    void error_setSalary_inactiveEmployee_returns409() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + inactiveEmployeeId + "/salary")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 5000.00}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Error — EMPLOYEE calling POST /salary returns 403")
    void error_setSalary_asEmployee_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 5000.00}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Error — Non-existent employee returns 404")
    void error_setSalary_nonExistentEmployee_returns404() throws Exception {
        String randomId = java.util.UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/employees/" + randomId + "/salary")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 5000.00}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Error — amount=0 returns 400")
    void error_setSalary_zeroAmount_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Error — No token returns 401")
    void error_setSalary_noToken_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/employees/" + activeEmployeeId + "/salary")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 5000.00}"))
                .andExpect(status().isUnauthorized());
    }
}
