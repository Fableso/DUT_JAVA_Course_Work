package com.hrms.leave;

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
import com.hrms.leave.domain.model.LeaveBalance;
import com.hrms.leave.domain.model.LeaveRequest;
import com.hrms.leave.domain.model.LeaveStatus;
import com.hrms.leave.domain.model.LeaveType;
import com.hrms.leave.repository.LeaveBalanceRepository;
import com.hrms.leave.repository.LeaveRequestRepository;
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

class LeaveIntegrationTest extends IntegrationTestBase {

    @Autowired private LeaveRequestRepository leaveRequestRepository;
    @Autowired private LeaveBalanceRepository leaveBalanceRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private String employeeToken;
    private String managerToken;
    private String hrToken;
    private Employee emp;
    private Employee managerEmp;
    private Department dept;

    @BeforeEach
    void setUp() {
        leaveRequestRepository.deleteAll();
        leaveBalanceRepository.deleteAll();
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
        positionRepository.deleteAll();

        dept = EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Developer");

        User empUser = userRepository.save(User.builder()
                .email("employee@leave.test").passwordHash(passwordEncoder.encode("Pass1"))
                .role(Role.EMPLOYEE).active(true).mustChangePassword(false).build());
        User mgrUser = userRepository.save(User.builder()
                .email("manager@leave.test").passwordHash(passwordEncoder.encode("Pass1"))
                .role(Role.DEPT_MANAGER).active(true).mustChangePassword(false).build());
        User hrUser = userRepository.save(User.builder()
                .email("hr@leave.test").passwordHash(passwordEncoder.encode("Pass1"))
                .role(Role.HR_MANAGER).active(true).mustChangePassword(false).build());

        emp = employeeRepository.save(Employee.builder()
                .employeeNumber("EMP001").firstName("Іван").lastName("Іванов")
                .dateOfBirth(LocalDate.of(1990, 1, 1)).email("emp.work@test.com")
                .phone("+380000000001").taxId("1234567890").passportNumber("AA000001")
                .departmentId(dept.getId()).positionId(pos.getId()).userId(empUser.getId())
                .hireDate(LocalDate.of(2020, 1, 1)).employmentType(EmploymentType.FULL_TIME)
                .salary(BigDecimal.valueOf(50000)).active(true).build());

        managerEmp = employeeRepository.save(Employee.builder()
                .employeeNumber("EMP002").firstName("Петро").lastName("Петров")
                .dateOfBirth(LocalDate.of(1985, 1, 1)).email("mgr.work@test.com")
                .phone("+380000000002").taxId("0987654321").passportNumber("AA000002")
                .departmentId(dept.getId()).positionId(pos.getId()).userId(mgrUser.getId())
                .hireDate(LocalDate.of(2018, 1, 1)).employmentType(EmploymentType.FULL_TIME)
                .salary(BigDecimal.valueOf(60000)).active(true).build());

        leaveBalanceRepository.save(LeaveBalance.builder()
                .employeeId(emp.getId()).year(LocalDate.now().getYear()).totalDays(24).usedDays(0).build());

        employeeToken = jwtUtil.generateToken(empUser.getId(), empUser.getEmail(), empUser.getRole());
        managerToken  = jwtUtil.generateToken(mgrUser.getId(), mgrUser.getEmail(), mgrUser.getRole());
        hrToken       = jwtUtil.generateToken(hrUser.getId(), hrUser.getEmail(), hrUser.getRole());
    }

    @Test
    @DisplayName("US013-AC1,AC4 — Employee submits vacation and sees it as PENDING")
    void us013_submitVacation_returnsPending() throws Exception {
        LocalDate start = LocalDate.now().plusDays(10);
        LocalDate end   = start.plusDays(4);

        mockMvc.perform(post("/api/v1/leave/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"VACATION","startDate":"%s","endDate":"%s"}
                                """.formatted(start, end))
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.type").value("VACATION"));

        mockMvc.perform(get("/api/v1/leave/requests/my")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    @DisplayName("US013-AC2 — Sick leave counts all calendar days")
    void us013_sickLeave_countsCalendarDays() throws Exception {
        LocalDate start = LocalDate.now().minusDays(1);
        LocalDate end   = start.plusDays(4); 

        mockMvc.perform(post("/api/v1/leave/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SICK_LEAVE","startDate":"%s","endDate":"%s"}
                                """.formatted(start, end))
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.daysCount").value(5));
    }

    @Test
    @DisplayName("US013-AC3 — Overlapping request returns 409")
    void us013_overlappingRequest_returns409() throws Exception {
        LocalDate start = LocalDate.now().plusDays(10);
        leaveRequestRepository.save(LeaveRequest.builder()
                .employeeId(emp.getId()).type(LeaveType.VACATION)
                .startDate(start).endDate(start.plusDays(5))
                .daysCount(4).status(LeaveStatus.PENDING).build());

        mockMvc.perform(post("/api/v1/leave/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"VACATION","startDate":"%s","endDate":"%s"}
                                """.formatted(start.plusDays(2), start.plusDays(7)))
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("US013-AC6 — Sick leave backdated 5 days allowed; 6 days returns 400")
    void us013_backdateSickLeave_validityCheck() throws Exception {
        LocalDate within5 = LocalDate.now().minusDays(4);
        mockMvc.perform(post("/api/v1/leave/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SICK_LEAVE","startDate":"%s","endDate":"%s"}
                                """.formatted(within5, LocalDate.now()))
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isCreated());

        LocalDate tooOld = LocalDate.now().minusDays(6);
        mockMvc.perform(post("/api/v1/leave/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"SICK_LEAVE","startDate":"%s","endDate":"%s"}
                                """.formatted(tooOld, LocalDate.now()))
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("US014-AC1,AC3 — DEPT_MANAGER approves own dept request → APPROVED_BY_MANAGER")
    void us014_managerApproves_statusChanges() throws Exception {
        LeaveRequest req = leaveRequestRepository.save(LeaveRequest.builder()
                .employeeId(emp.getId()).type(LeaveType.VACATION)
                .startDate(LocalDate.now().plusDays(10))
                .endDate(LocalDate.now().plusDays(14))
                .daysCount(5).status(LeaveStatus.PENDING).build());

        mockMvc.perform(post("/api/v1/leave/requests/{id}/approve-manager", req.getId())
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED_BY_MANAGER"));

        mockMvc.perform(get("/api/v1/leave/requests/pending")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("US014-AC4 — HR_MANAGER final approval → APPROVED; balance decremented")
    void us014_hrApproves_balanceDecremented() throws Exception {
        int year = LocalDate.now().getYear();
        LeaveRequest req = leaveRequestRepository.save(LeaveRequest.builder()
                .employeeId(emp.getId()).type(LeaveType.VACATION)
                .startDate(LocalDate.now().plusDays(10))
                .endDate(LocalDate.now().plusDays(14))
                .daysCount(5).status(LeaveStatus.APPROVED_BY_MANAGER).build());

        mockMvc.perform(post("/api/v1/leave/requests/{id}/approve-hr", req.getId())
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeIdAndYear(emp.getId(), year).orElseThrow();
        assertThat(balance.getUsedDays()).isEqualTo(5);
    }

    @Test
    @DisplayName("US014-AC4,AC5 — HR rejects with reason → REJECTED visible to employee")
    void us014_hrRejects_reasonVisible() throws Exception {
        LeaveRequest req = leaveRequestRepository.save(LeaveRequest.builder()
                .employeeId(emp.getId()).type(LeaveType.VACATION)
                .startDate(LocalDate.now().plusDays(10))
                .endDate(LocalDate.now().plusDays(14))
                .daysCount(5).status(LeaveStatus.PENDING).build());

        mockMvc.perform(post("/api/v1/leave/requests/{id}/reject", req.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reason":"Заплановані роботи"}
                                """)
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReason").value("Заплановані роботи"));

        mockMvc.perform(get("/api/v1/leave/requests/my")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(jsonPath("$[0].status").value("REJECTED"))
                .andExpect(jsonPath("$[0].rejectionReason").value("Заплановані роботи"));
    }

    @Test
    @DisplayName("US015-AC5 — HR adjusts balance with reason")
    void us015_adjustBalance() throws Exception {
        int year = LocalDate.now().getYear();

        mockMvc.perform(post("/api/v1/leave/balances/{id}/adjust", emp.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("year", String.valueOf(year))
                        .content("""
                                {"delta":5,"reason":"Перенесення з минулого року"}
                                """)
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDays").value(29));
    }

    @Test
    @DisplayName("US015-AC6 — Year-end accrual sets 24 days for all active employees")
    void us015_accrueForYear() throws Exception {
        int nextYear = LocalDate.now().getYear() + 1;

        mockMvc.perform(post("/api/v1/leave/balances/accrue")
                        .param("year", String.valueOf(nextYear))
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk());

        LeaveBalance balance = leaveBalanceRepository
                .findByEmployeeIdAndYear(emp.getId(), nextYear).orElseThrow();
        assertThat(balance.getTotalDays()).isEqualTo(24);
        assertThat(balance.getUsedDays()).isEqualTo(0);
    }

    @Test
    @DisplayName("US016-AC4 — Calendar returns only APPROVED leaves")
    void us016_calendarShowsOnlyApproved() throws Exception {
        LocalDate start = LocalDate.now().withDayOfMonth(5);
        leaveRequestRepository.save(LeaveRequest.builder()
                .employeeId(emp.getId()).type(LeaveType.VACATION)
                .startDate(start).endDate(start.plusDays(3))
                .daysCount(4).status(LeaveStatus.PENDING).build());
        leaveRequestRepository.save(LeaveRequest.builder()
                .employeeId(emp.getId()).type(LeaveType.VACATION)
                .startDate(start.plusDays(10)).endDate(start.plusDays(14))
                .daysCount(5).status(LeaveStatus.APPROVED).build());

        mockMvc.perform(get("/api/v1/leave/calendar")
                        .param("departmentId", dept.getId().toString())
                        .param("year", String.valueOf(LocalDate.now().getYear()))
                        .param("month", String.valueOf(LocalDate.now().getMonthValue()))
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("VACATION"));
    }

    @Test
    @DisplayName("No token → 401")
    void noToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/leave/requests/my"))
                .andExpect(status().isUnauthorized());
    }
}
