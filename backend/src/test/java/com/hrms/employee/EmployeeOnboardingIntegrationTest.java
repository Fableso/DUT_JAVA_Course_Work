package com.hrms.employee;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.domain.model.User;
import com.hrms.auth.repository.UserRepository;
import com.hrms.auth.security.JwtUtil;
import com.hrms.config.IntegrationTestBase;
import com.hrms.employee.domain.model.Department;
import com.hrms.employee.domain.model.Position;
import com.hrms.employee.repository.DepartmentRepository;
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

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmployeeOnboardingIntegrationTest extends IntegrationTestBase {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String hrToken;
    private String employeeToken;
    private String deptId;
    private String posId;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
        positionRepository.deleteAll();

        User admin = UserFixtures.persistUser(
                userRepository, "admin_emp@test.com", "Admin123", Role.ADMIN, passwordEncoder);
        adminToken = "Bearer " + jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        User hr = UserFixtures.persistUser(
                userRepository, "hr_emp@test.com", "Hr1234567", Role.HR_MANAGER, passwordEncoder);
        hrToken = "Bearer " + jwtUtil.generateToken(hr.getId(), hr.getEmail(), hr.getRole());

        User emp = UserFixtures.persistUser(
                userRepository, "emp_emp@test.com", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        employeeToken = "Bearer " + jwtUtil.generateToken(emp.getId(), emp.getEmail(), emp.getRole());

        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        deptId = dept.getId().toString();

        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Senior Developer");
        posId = pos.getId().toString();
    }

    private String validRequest(String email) {
        return """
                {
                  "firstName": "Іван",
                  "lastName": "Петренко",
                  "middleName": "Олексійович",
                  "dateOfBirth": "1990-05-15",
                  "gender": "MALE",
                  "email": "%s",
                  "phone": "+380671234567",
                  "address": "Київ",
                  "taxId": "1234567890",
                  "passportNumber": "AA123456",
                  "departmentId": "%s",
                  "positionId": "%s",
                  "hireDate": "%s",
                  "employmentType": "FULL_TIME",
                  "salary": 50000
                }
                """.formatted(email, deptId, posId, LocalDate.now().toString());
    }

    @Test
    @DisplayName("AC1+AC2+AC3+AC4 — POST /api/v1/employees creates employee with auto-generated number and user account (admin)")
    void ac1234_createEmployee_asAdmin_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("ivan@test.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.employeeNumber").value(org.hamcrest.Matchers.matchesRegex("EMP-\\d{5}")))
                .andExpect(jsonPath("$.firstName").value("Іван"))
                .andExpect(jsonPath("$.lastName").value("Петренко"))
                .andExpect(jsonPath("$.fullName").value("Петренко Іван Олексійович"))
                .andExpect(jsonPath("$.email").value("ivan@test.com"))
                .andExpect(jsonPath("$.departmentName").value("Engineering"))
                .andExpect(jsonPath("$.positionTitle").value("Senior Developer"))
                .andExpect(jsonPath("$.active").value(true));

        assertThat(employeeRepository.count()).isEqualTo(1);

        var createdEmployee = employeeRepository.findAll().get(0);
        assertThat(createdEmployee.getUserId()).isNotNull();

        User autoUser = userRepository.findById(createdEmployee.getUserId()).orElseThrow();
        assertThat(autoUser.getRole()).isEqualTo(Role.EMPLOYEE);
        assertThat(autoUser.isMustChangePassword()).isTrue();
        assertThat(autoUser.getEmail()).isEqualTo("ivan@test.com");
    }

    @Test
    @DisplayName("AC1+AC2 — POST /api/v1/employees creates employee (HR Manager)")
    void ac12_createEmployee_asHr_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("hr.created@test.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeNumber").isNotEmpty());
    }

    @Test
    @DisplayName("AC3 — Two employees get sequential unique employee numbers")
    void ac3_twoEmployees_getSequentialNumbers() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("emp1@test.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("emp2@test.com")))
                .andExpect(status().isCreated());

        var employees = employeeRepository.findAll();
        assertThat(employees).hasSize(2);
        assertThat(employees.get(0).getEmployeeNumber()).isNotEqualTo(employees.get(1).getEmployeeNumber());
    }

    @Test
    @DisplayName("AC5 — taxId not 10 digits returns 400")
    void ac5_invalidTaxId_returns400() throws Exception {
        String body = """
                {
                  "firstName": "Іван", "lastName": "Петренко",
                  "dateOfBirth": "1990-05-15", "email": "v@test.com",
                  "phone": "+380671234567", "taxId": "12345",
                  "passportNumber": "AA123456",
                  "departmentId": "%s", "positionId": "%s",
                  "hireDate": "%s", "employmentType": "FULL_TIME"
                }
                """.formatted(deptId, posId, LocalDate.now());

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        assertThat(employeeRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC5 — duplicate email returns 409")
    void ac5_duplicateEmail_returns409() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("dup@test.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("dup@test.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Employee email already exists"));

        assertThat(employeeRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC5 — hireDate more than 30 days in the past returns 400")
    void ac5_hireDateTooFarInPast_returns400() throws Exception {
        String oldDate = LocalDate.now().minusDays(31).toString();
        String body = """
                {
                  "firstName": "Іван", "lastName": "Петренко",
                  "dateOfBirth": "1990-05-15", "email": "new@test.com",
                  "phone": "+380671234567", "taxId": "1234567890",
                  "passportNumber": "AA123456",
                  "departmentId": "%s", "positionId": "%s",
                  "hireDate": "%s", "employmentType": "FULL_TIME"
                }
                """.formatted(deptId, posId, oldDate);

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid hire date"));

        assertThat(employeeRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC5 — invalid phone format returns 400")
    void ac5_invalidPhone_returns400() throws Exception {
        String body = """
                {
                  "firstName": "Іван", "lastName": "Петренко",
                  "dateOfBirth": "1990-05-15", "email": "ph@test.com",
                  "phone": "0671234567",
                  "taxId": "1234567890", "passportNumber": "AA123456",
                  "departmentId": "%s", "positionId": "%s",
                  "hireDate": "%s", "employmentType": "FULL_TIME"
                }
                """.formatted(deptId, posId, LocalDate.now());

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC5 — non-existent departmentId returns 404")
    void ac5_invalidDepartmentId_returns404() throws Exception {
        String body = """
                {
                  "firstName": "Іван", "lastName": "Петренко",
                  "dateOfBirth": "1990-05-15", "email": "nd@test.com",
                  "phone": "+380671234567", "taxId": "1234567890",
                  "passportNumber": "AA123456",
                  "departmentId": "00000000-0000-0000-0000-000000000000",
                  "positionId": "%s",
                  "hireDate": "%s", "employmentType": "FULL_TIME"
                }
                """.formatted(posId, LocalDate.now());

        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());

        assertThat(employeeRepository.count()).isZero();
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/employees lists newly created employee")
    void ac6_newEmployee_appearsInList() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("list@test.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/employees")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("list@test.com"))
                .andExpect(jsonPath("$[0].employeeNumber").value(org.hamcrest.Matchers.matchesRegex("EMP-\\d{5}")));
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/employees/{id} returns employee detail")
    void ac6_getEmployeeById_returns200() throws Exception {
        String createResponse = mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("detail@test.com")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(createResponse).get("id").asText();

        mockMvc.perform(get("/api/v1/employees/" + id)
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.fullName").value("Петренко Іван Олексійович"));
    }

    @Test
    @DisplayName("POST /api/v1/employees without token returns 401")
    void createEmployee_noToken_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("unauth@test.com")))
                .andExpect(status().isUnauthorized());

        assertThat(employeeRepository.count()).isZero();
    }

    @Test
    @DisplayName("POST /api/v1/employees as EMPLOYEE returns 403")
    void createEmployee_asEmployee_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest("forbidden@test.com")))
                .andExpect(status().isForbidden());

        assertThat(employeeRepository.count()).isZero();
    }
}
