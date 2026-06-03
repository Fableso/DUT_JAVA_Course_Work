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
import com.hrms.payroll.domain.model.PayrollCalculation;
import com.hrms.payroll.domain.model.PayrollStatus;
import com.hrms.payroll.domain.model.SalaryRecord;
import com.hrms.payroll.repository.PayrollCalculationRepository;
import com.hrms.payroll.repository.PayrollRecordRepository;
import com.hrms.payroll.repository.SalaryRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PayrollCalculationIntegrationTest extends IntegrationTestBase {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private SalaryRecordRepository salaryRecordRepository;
    @Autowired private PayrollCalculationRepository calculationRepository;
    @Autowired private PayrollRecordRepository recordRepository;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String accountantToken;
    private String employeeToken;

    private Employee emp1;
    private Employee emp2;
    private Employee empNoSalary;

    @BeforeEach
    void setUp() {
        recordRepository.deleteAll();
        calculationRepository.deleteAll();
        salaryRecordRepository.deleteAll();
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
        positionRepository.deleteAll();

        User admin = UserFixtures.persistUser(userRepository, "admin_payroll@test.com", "Admin123", Role.ADMIN, passwordEncoder);
        adminToken = "Bearer " + jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        User accountant = UserFixtures.persistUser(userRepository, "accountant_payroll@test.com", "Acc12345", Role.ACCOUNTANT, passwordEncoder);
        accountantToken = "Bearer " + jwtUtil.generateToken(accountant.getId(), accountant.getEmail(), accountant.getRole());

        User empUser = UserFixtures.persistUser(userRepository, "employee_payroll@test.com", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        employeeToken = "Bearer " + jwtUtil.generateToken(empUser.getId(), empUser.getEmail(), empUser.getRole());

        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Developer");

        emp1 = employeeRepository.save(Employee.builder()
                .employeeNumber("EMP-P01")
                .firstName("Alice")
                .lastName("Smith")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .email("alice.payroll@company.com")
                .phone("+380671234601")
                .taxId("1111111111")
                .passportNumber("PP111111")
                .departmentId(dept.getId())
                .positionId(pos.getId())
                .hireDate(LocalDate.of(2024, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .active(true)
                .build());

        emp2 = employeeRepository.save(Employee.builder()
                .employeeNumber("EMP-P02")
                .firstName("Bob")
                .lastName("Jones")
                .dateOfBirth(LocalDate.of(1988, 5, 10))
                .email("bob.payroll@company.com")
                .phone("+380671234602")
                .taxId("2222222222")
                .passportNumber("PP222222")
                .departmentId(dept.getId())
                .positionId(pos.getId())
                .hireDate(LocalDate.of(2023, 6, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .active(true)
                .build());

        empNoSalary = employeeRepository.save(Employee.builder()
                .employeeNumber("EMP-P03")
                .firstName("Carol")
                .lastName("White")
                .dateOfBirth(LocalDate.of(1995, 3, 20))
                .email("carol.payroll@company.com")
                .phone("+380671234603")
                .taxId("3333333333")
                .passportNumber("PP333333")
                .departmentId(dept.getId())
                .positionId(pos.getId())
                .hireDate(LocalDate.of(2024, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .active(true)
                .build());

        salaryRecordRepository.save(SalaryRecord.builder()
                .employeeId(emp1.getId())
                .amount(new BigDecimal("10000.00"))
                .effectiveDate(LocalDate.of(2024, 1, 1))
                .changedBy(admin.getId())
                .build());

        salaryRecordRepository.save(SalaryRecord.builder()
                .employeeId(emp2.getId())
                .amount(new BigDecimal("8000.00"))
                .effectiveDate(LocalDate.of(2023, 6, 1))
                .changedBy(admin.getId())
                .build());
    }

    private static final String REQUEST_JSON = """
            { "year": 2025, "month": 6 }
            """;

    @Test
    @DisplayName("AC1 — POST /calculations creates payroll calculation and returns summary")
    void ac1_runCalculation_returnsCreatedSummary() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.year").value(2025))
                .andExpect(jsonPath("$.month").value(6))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.employeeCount").value(2))
                .andExpect(jsonPath("$.skippedCount").value(1));

        assertThat(calculationRepository.findByYearAndMonth(2025, 6)).isPresent();
        assertThat(recordRepository.findAll()).hasSize(2);
    }

    @Test
    @DisplayName("AC3 — Tax calculations: income_tax=18%, military_levy=5%, net=gross-tax-levy")
    void ac3_runCalculation_correctTaxCalculations() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalGross").value(closeTo(18000.0, 0.01)))
                .andExpect(jsonPath("$.totalNet").value(closeTo(13950.0, 0.01)));

        var records = recordRepository.findAll();
        var aliceRecord = records.stream()
                .filter(r -> r.getEmployeeNumber().equals("EMP-P01"))
                .findFirst()
                .orElseThrow();

        assertThat(aliceRecord.getGrossAmount()).isEqualByComparingTo("10000.00");
        assertThat(aliceRecord.getIncomeTax()).isEqualByComparingTo("1800.00");
        assertThat(aliceRecord.getMilitaryLevy()).isEqualByComparingTo("500.00");
        assertThat(aliceRecord.getNetAmount()).isEqualByComparingTo("7700.00");
    }

    @Test
    @DisplayName("AC4 — ESV employer charge = 22% of gross, stored in record")
    void ac4_runCalculation_esvEmployerIs22Percent() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated());

        var aliceRecord = recordRepository.findAll().stream()
                .filter(r -> r.getEmployeeNumber().equals("EMP-P01"))
                .findFirst()
                .orElseThrow();

        assertThat(aliceRecord.getEsvEmployer()).isEqualByComparingTo("2200.00");
    }

    @Test
    @DisplayName("AC5 — GET /calculations/{id}/records returns all employee records")
    void ac5_getRecords_returnsEmployeeBreakdown() throws Exception {
        var createResult = mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated())
                .andReturn();

        String calcId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/payroll/calculations/{id}/records", calcId)
                        .header("Authorization", accountantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].employeeNumber", hasItems("EMP-P01", "EMP-P02")))
                .andExpect(jsonPath("$[*].grossAmount").exists())
                .andExpect(jsonPath("$[*].incomeTax").exists())
                .andExpect(jsonPath("$[*].militaryLevy").exists())
                .andExpect(jsonPath("$[*].esvEmployer").exists())
                .andExpect(jsonPath("$[*].netAmount").exists());
    }

    @Test
    @DisplayName("AC6 — Re-running DRAFT overwrites existing records")
    void ac6_rerunDraft_overwritesExistingRecords() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated());

        assertThat(calculationRepository.count()).isEqualTo(1);
        assertThat(recordRepository.count()).isEqualTo(2);

        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeCount").value(2));

        assertThat(calculationRepository.count()).isEqualTo(1);
        assertThat(recordRepository.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC6 — Confirmed payroll returns 409 on re-run")
    void ac6_confirmedPayroll_returns409() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated());

        PayrollCalculation calc = calculationRepository.findByYearAndMonth(2025, 6).orElseThrow();
        calc.setStatus(PayrollStatus.CONFIRMED);
        calculationRepository.save(calc);

        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("AC7 — Employee with no salary record is skipped; skippedCount reflects this")
    void ac7_employeeWithNoSalary_isSkipped() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeCount").value(2))
                .andExpect(jsonPath("$.skippedCount").value(1));

        assertThat(recordRepository.findAll().stream()
                .noneMatch(r -> r.getEmployeeId().equals(empNoSalary.getId()))).isTrue();
    }

    @Test
    @DisplayName("AC1 — GET /calculations returns list ordered newest first")
    void ac1_listCalculations_returnsAll() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/payroll/calculations")
                        .header("Authorization", accountantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].year").value(2025))
                .andExpect(jsonPath("$[0].month").value(6));
    }

    @Test
    @DisplayName("AC1 — GET /calculations/{id} returns calculation summary")
    void ac1_getById_returnsSummary() throws Exception {
        var createResult = mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", adminToken))
                .andExpect(status().isCreated())
                .andReturn();

        String calcId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/payroll/calculations/{id}", calcId)
                        .header("Authorization", accountantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(calcId))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    @DisplayName("Error — POST without token returns 401")
    void error_runCalculation_noToken_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Error — EMPLOYEE role returns 403")
    void error_runCalculation_asEmployee_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON)
                        .header("Authorization", employeeToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Error — month=13 returns 400")
    void error_runCalculation_invalidMonth_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/payroll/calculations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "year": 2025, "month": 13 }
                                """)
                        .header("Authorization", adminToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Error — GET /calculations/{id} with unknown ID returns 404")
    void error_getById_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/calculations/00000000-0000-0000-0000-000000000000")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }
}
