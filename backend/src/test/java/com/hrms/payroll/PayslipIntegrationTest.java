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
import com.hrms.payroll.domain.model.PayrollRecord;
import com.hrms.payroll.domain.model.PayrollStatus;
import com.hrms.payroll.repository.PayrollCalculationRepository;
import com.hrms.payroll.repository.PayrollRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PayslipIntegrationTest extends IntegrationTestBase {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private PayrollCalculationRepository calculationRepository;
    @Autowired private PayrollRecordRepository recordRepository;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private String employeeToken;      
    private String employee2Token;     
    private String accountantToken;
    private String hrManagerToken;
    private String noEmployeeToken;    

    private Employee emp1;
    private Employee emp2;

    private PayrollRecord draftRecord;
    private PayrollRecord confirmedRecord;

    @BeforeEach
    void setUp() {
        recordRepository.deleteAll();
        calculationRepository.deleteAll();
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
        positionRepository.deleteAll();

        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        Position   pos  = EmployeeFixtures.persistPosition(positionRepository, "Developer");

        User empUser1 = UserFixtures.persistUser(userRepository, "emp1@payslip.test", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        User empUser2 = UserFixtures.persistUser(userRepository, "emp2@payslip.test", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        User accUser  = UserFixtures.persistUser(userRepository, "acc@payslip.test",  "Acc12345", Role.ACCOUNTANT, passwordEncoder);
        User hrUser   = UserFixtures.persistUser(userRepository, "hr@payslip.test",   "Hr123456", Role.HR_MANAGER, passwordEncoder);
        User noEmpUser = UserFixtures.persistUser(userRepository, "nolink@payslip.test", "No123456", Role.EMPLOYEE, passwordEncoder);

        employeeToken   = "Bearer " + jwtUtil.generateToken(empUser1.getId(), empUser1.getEmail(), empUser1.getRole());
        employee2Token  = "Bearer " + jwtUtil.generateToken(empUser2.getId(), empUser2.getEmail(), empUser2.getRole());
        accountantToken = "Bearer " + jwtUtil.generateToken(accUser.getId(), accUser.getEmail(), accUser.getRole());
        hrManagerToken  = "Bearer " + jwtUtil.generateToken(hrUser.getId(), hrUser.getEmail(), hrUser.getRole());
        noEmployeeToken = "Bearer " + jwtUtil.generateToken(noEmpUser.getId(), noEmpUser.getEmail(), noEmpUser.getRole());

        emp1 = employeeRepository.save(Employee.builder()
                .employeeNumber("EMP-PS01")
                .firstName("Anna").lastName("Kovalenko")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .email("anna@company.com").phone("+380671110001")
                .taxId("1010101010").passportNumber("PS100001")
                .departmentId(dept.getId()).positionId(pos.getId())
                .hireDate(LocalDate.of(2023, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .userId(empUser1.getId())
                .active(true).build());

        emp2 = employeeRepository.save(Employee.builder()
                .employeeNumber("EMP-PS02")
                .firstName("Ivan").lastName("Petrenko")
                .dateOfBirth(LocalDate.of(1988, 5, 10))
                .email("ivan@company.com").phone("+380671110002")
                .taxId("2020202020").passportNumber("PS200002")
                .departmentId(dept.getId()).positionId(pos.getId())
                .hireDate(LocalDate.of(2022, 6, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .userId(empUser2.getId())
                .active(true).build());

        PayrollCalculation draftCalc = calculationRepository.save(PayrollCalculation.builder()
                .year(2025).month(1)
                .status(PayrollStatus.DRAFT)
                .employeeCount(1).skippedCount(0)
                .totalGross(new BigDecimal("30000.00"))
                .totalNet(new BigDecimal("22950.00"))
                .build());

        draftRecord = recordRepository.save(PayrollRecord.builder()
                .calculationId(draftCalc.getId())
                .employeeId(emp1.getId())
                .employeeNumber("EMP-PS01")
                .fullName("Kovalenko Anna")
                .departmentId(dept.getId())
                .departmentName("Engineering")
                .vacationDays(3)
                .sickDays(1)
                .grossAmount(new BigDecimal("30000.00"))
                .incomeTax(new BigDecimal("5400.00"))
                .militaryLevy(new BigDecimal("1500.00"))
                .esvEmployer(new BigDecimal("6600.00"))
                .netAmount(new BigDecimal("23100.00"))
                .build());

        PayrollCalculation confirmedCalc = calculationRepository.save(PayrollCalculation.builder()
                .year(2024).month(12)
                .status(PayrollStatus.CONFIRMED)
                .employeeCount(1).skippedCount(0)
                .totalGross(new BigDecimal("30000.00"))
                .totalNet(new BigDecimal("22950.00"))
                .build());

        confirmedRecord = recordRepository.save(PayrollRecord.builder()
                .calculationId(confirmedCalc.getId())
                .employeeId(emp1.getId())
                .employeeNumber("EMP-PS01")
                .fullName("Kovalenko Anna")
                .departmentId(dept.getId())
                .departmentName("Engineering")
                .vacationDays(0)
                .sickDays(0)
                .grossAmount(new BigDecimal("30000.00"))
                .incomeTax(new BigDecimal("5400.00"))
                .militaryLevy(new BigDecimal("1500.00"))
                .esvEmployer(new BigDecimal("6600.00"))
                .netAmount(new BigDecimal("23100.00"))
                .build());
    }

    @Test
    @DisplayName("AC1 — GET /my returns own payslips sorted by year/month DESC")
    void ac1_getMyPayslips_returnsBothStatuses() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my")
                        .header("Authorization", employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].year").value(2025))
                .andExpect(jsonPath("$[0].month").value(1))
                .andExpect(jsonPath("$[0].calculationStatus").value("DRAFT"))
                .andExpect(jsonPath("$[1].year").value(2024))
                .andExpect(jsonPath("$[1].month").value(12))
                .andExpect(jsonPath("$[1].calculationStatus").value("CONFIRMED"));
    }

    @Test
    @DisplayName("AC1 — GET /my returns empty list when employee has no payslips")
    void ac1_getMyPayslips_emptyWhenNoRecords() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my")
                        .header("Authorization", employee2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("AC2 — GET /my/{recordId} returns full payslip details")
    void ac2_getMyPayslip_returnsAllFields() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my/" + draftRecord.getId())
                        .header("Authorization", employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recordId").value(draftRecord.getId().toString()))
                .andExpect(jsonPath("$.year").value(2025))
                .andExpect(jsonPath("$.month").value(1))
                .andExpect(jsonPath("$.calculationStatus").value("DRAFT"))
                .andExpect(jsonPath("$.fullName").value("Kovalenko Anna"))
                .andExpect(jsonPath("$.departmentName").value("Engineering"))
                .andExpect(jsonPath("$.vacationDays").value(3))
                .andExpect(jsonPath("$.sickDays").value(1))
                .andExpect(jsonPath("$.grossAmount").value(30000.00))
                .andExpect(jsonPath("$.incomeTax").value(5400.00))
                .andExpect(jsonPath("$.militaryLevy").value(1500.00))
                .andExpect(jsonPath("$.esvEmployer").value(6600.00))
                .andExpect(jsonPath("$.netAmount").value(23100.00));
    }

    @Test
    @DisplayName("AC3 — GET /my/{recordId}/pdf returns PDF for CONFIRMED payslip")
    void ac3_downloadPdf_confirmedPayslip_returnsPdf() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my/" + confirmedRecord.getId() + "/pdf")
                        .header("Authorization", employeeToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("application/pdf")))
                .andExpect(header().string("Content-Disposition", containsString("attachment")));
    }

    @Test
    @DisplayName("AC3 — GET /my/{recordId}/pdf returns 409 for DRAFT payslip")
    void ac3_downloadPdf_draftPayslip_returns409() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my/" + draftRecord.getId() + "/pdf")
                        .header("Authorization", employeeToken))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("AC4 — GET /my/{recordId} with another employee's record returns 403")
    void ac4_getOtherEmployeePayslip_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my/" + draftRecord.getId())
                        .header("Authorization", employee2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC4 — GET /my/{recordId}/pdf with another employee's record returns 403")
    void ac4_downloadOtherEmployeePdf_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my/" + confirmedRecord.getId() + "/pdf")
                        .header("Authorization", employee2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC4 — User with no employee record gets 404 on /my")
    void ac4_noEmployeeRecord_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my")
                        .header("Authorization", noEmployeeToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("AC5 — ACCOUNTANT can retrieve all payslips for any employee (DRAFT + CONFIRMED)")
    void ac5_accountant_canSeeAllStatuses() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/employee/" + emp1.getId())
                        .header("Authorization", accountantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].calculationStatus", hasItems("DRAFT", "CONFIRMED")));
    }

    @Test
    @DisplayName("AC5 — HR_MANAGER sees only CONFIRMED payslips for any employee")
    void ac5_hrManager_seesConfirmedOnly() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/employee/" + emp1.getId())
                        .header("Authorization", hrManagerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].calculationStatus").value("CONFIRMED"));
    }

    @Test
    @DisplayName("AC5 — EMPLOYEE role cannot access /employee/{id} endpoint — 403")
    void ac5_employeeRole_cannotUseEmployeeEndpoint_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/employee/" + emp1.getId())
                        .header("Authorization", employeeToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Error — GET /my without token returns 401")
    void error_noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Error — GET /my/{recordId} with unknown ID returns 404")
    void error_unknownRecordId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/payroll/payslips/my/00000000-0000-0000-0000-000000000000")
                        .header("Authorization", employeeToken))
                .andExpect(status().isNotFound());
    }
}
