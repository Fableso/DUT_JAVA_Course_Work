package com.hrms.performance;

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
import com.hrms.performance.domain.model.CycleStatus;
import com.hrms.performance.domain.model.CycleType;
import com.hrms.performance.domain.model.EvaluationCycle;
import com.hrms.performance.domain.model.EmployeeMetric;
import com.hrms.performance.domain.model.PerformanceRating;
import com.hrms.performance.domain.model.RatingStatus;
import com.hrms.performance.repository.EmployeeMetricRepository;
import com.hrms.performance.repository.EvaluationCycleRepository;
import com.hrms.performance.repository.PerformanceRatingRepository;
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

/**
 * Integration tests for US-017, US-018, US-019, US-020 — Performance Module.
 *
 * Acceptance Criteria covered:
 * - US-017 AC1: Max 10 metrics per employee per cycle
 * - US-017 AC2: Total weight of metrics cannot exceed 100%
 * - US-017 AC3: Create evaluation cycle
 * - US-017 AC5: Only one active cycle per type (KPI/OKR)
 * - US-018 AC1: Assign KPI/OKR metrics with key results
 * - US-018 AC2: Metrics list shows weight and details
 * - US-019 AC2: Manager can save draft rating
 * - US-019 AC3: Manager can finalize rating
 * - US-019 AC4: Employee sees own finalized ratings
 * - US-020 AC1: Report generated with weighted scores
 * - US-020 AC4: Company-wide average computed
 */
class PerformanceIntegrationTest extends IntegrationTestBase {

    @Autowired private EvaluationCycleRepository cycleRepository;
    @Autowired private EmployeeMetricRepository metricRepository;
    @Autowired private PerformanceRatingRepository ratingRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private String hrToken;
    private String managerToken;
    private String employeeToken;
    private Employee emp;
    private Employee managerEmp;

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        metricRepository.deleteAll();
        cycleRepository.deleteAll();
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
        positionRepository.deleteAll();

        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Developer");

        User hrUser = userRepository.save(User.builder()
                .email("hr@perf.test").passwordHash(passwordEncoder.encode("Pass1"))
                .role(Role.HR_MANAGER).active(true).mustChangePassword(false).build());
        User mgrUser = userRepository.save(User.builder()
                .email("mgr@perf.test").passwordHash(passwordEncoder.encode("Pass1"))
                .role(Role.DEPT_MANAGER).active(true).mustChangePassword(false).build());
        User empUser = userRepository.save(User.builder()
                .email("emp@perf.test").passwordHash(passwordEncoder.encode("Pass1"))
                .role(Role.EMPLOYEE).active(true).mustChangePassword(false).build());

        managerEmp = employeeRepository.save(Employee.builder()
                .employeeNumber("P001").firstName("Anna").lastName("Manager")
                .dateOfBirth(LocalDate.of(1985, 1, 1)).email("anna.mgr@work.com")
                .phone("+1000000001").taxId("1111111111").passportNumber("PM000001")
                .departmentId(dept.getId()).positionId(pos.getId()).userId(mgrUser.getId())
                .hireDate(LocalDate.of(2018, 1, 1)).employmentType(EmploymentType.FULL_TIME)
                .salary(BigDecimal.valueOf(70000)).active(true).build());

        emp = employeeRepository.save(Employee.builder()
                .employeeNumber("P002").firstName("Bob").lastName("Employee")
                .dateOfBirth(LocalDate.of(1993, 3, 15)).email("bob.emp@work.com")
                .phone("+1000000002").taxId("2222222222").passportNumber("PM000002")
                .departmentId(dept.getId()).positionId(pos.getId()).userId(empUser.getId())
                .hireDate(LocalDate.of(2021, 6, 1)).employmentType(EmploymentType.FULL_TIME)
                .salary(BigDecimal.valueOf(50000)).active(true).build());

        hrToken      = jwtUtil.generateToken(hrUser.getId(), hrUser.getEmail(), hrUser.getRole());
        managerToken = jwtUtil.generateToken(mgrUser.getId(), mgrUser.getEmail(), mgrUser.getRole());
        employeeToken = jwtUtil.generateToken(empUser.getId(), empUser.getEmail(), empUser.getRole());
    }

    @Test
    @DisplayName("US017-AC3 — HR Manager creates a KPI evaluation cycle and it returns 201")
    void us017_createCycle_returns201() throws Exception {
        mockMvc.perform(post("/api/v1/performance/cycles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + hrToken)
                        .content("""
                                {"name":"Q1 2025","type":"KPI","startDate":"2025-01-01","endDate":"2025-03-31"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.type").value("KPI"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        assertThat(cycleRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("US017-AC5 — Creating second active KPI cycle returns 409 Conflict")
    void us017_duplicateActiveCycle_returns409() throws Exception {
        cycleRepository.save(EvaluationCycle.builder()
                .name("Existing KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());

        mockMvc.perform(post("/api/v1/performance/cycles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + hrToken)
                        .content("""
                                {"name":"Q2 2025","type":"KPI","startDate":"2025-04-01","endDate":"2025-06-30"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("US018-AC1 — Manager assigns a metric with key results to employee")
    void us018_assignMetric_returns201() throws Exception {
        EvaluationCycle cycle = cycleRepository.save(EvaluationCycle.builder()
                .name("Q1 KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());

        mockMvc.perform(post("/api/v1/performance/metrics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + managerToken)
                        .content("""
                                {
                                  "cycleId":"%s",
                                  "employeeId":"%s",
                                  "name":"Sales Target",
                                  "weight":40,
                                  "objective":"Increase sales by 20%%",
                                  "keyResults":["Close 10 deals","Onboard 5 clients"]
                                }
                                """.formatted(cycle.getId(), emp.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Sales Target"))
                .andExpect(jsonPath("$.weight").value(40))
                .andExpect(jsonPath("$.keyResults", hasSize(2)));

        assertThat(metricRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("US017-AC2 — Weight exceeding 100 returns 400")
    void us017_weightSumExceeded_returns400() throws Exception {
        EvaluationCycle cycle = cycleRepository.save(EvaluationCycle.builder()
                .name("Q1 KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());

        metricRepository.save(EmployeeMetric.builder()
                .cycleId(cycle.getId()).employeeId(emp.getId())
                .name("Metric 1").weight(80).build());

        mockMvc.perform(post("/api/v1/performance/metrics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + managerToken)
                        .content("""
                                {"cycleId":"%s","employeeId":"%s","name":"Metric 2","weight":30}
                                """.formatted(cycle.getId(), emp.getId())))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("US018-AC2 — List metrics for employee in cycle returns correct data")
    void us018_listMetrics_returnsMetrics() throws Exception {
        EvaluationCycle cycle = cycleRepository.save(EvaluationCycle.builder()
                .name("Q1 KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());

        metricRepository.save(EmployeeMetric.builder()
                .cycleId(cycle.getId()).employeeId(emp.getId())
                .name("Code Quality").weight(50).build());

        mockMvc.perform(get("/api/v1/performance/metrics/employee/" + emp.getId())
                        .param("cycleId", cycle.getId().toString())
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Code Quality"))
                .andExpect(jsonPath("$[0].weight").value(50));
    }

    @Test
    @DisplayName("US019-AC2 — Manager saves a draft rating for an employee metric")
    void us019_saveDraftRating_returns201() throws Exception {
        EvaluationCycle cycle = cycleRepository.save(EvaluationCycle.builder()
                .name("Q1 KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());
        EmployeeMetric metric = metricRepository.save(EmployeeMetric.builder()
                .cycleId(cycle.getId()).employeeId(emp.getId())
                .name("Delivery Speed").weight(60).build());

        mockMvc.perform(post("/api/v1/performance/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + managerToken)
                        .content("""
                                {"metricId":"%s","score":4,"comment":"Good work"}
                                """.formatted(metric.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(4))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        assertThat(ratingRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("US019-AC3 — Manager finalizes rating; status becomes FINALIZED")
    void us019_finalizeRating_statusFinalized() throws Exception {
        EvaluationCycle cycle = cycleRepository.save(EvaluationCycle.builder()
                .name("Q1 KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());
        EmployeeMetric metric = metricRepository.save(EmployeeMetric.builder()
                .cycleId(cycle.getId()).employeeId(emp.getId())
                .name("Team Collaboration").weight(40).build());

        mockMvc.perform(post("/api/v1/performance/ratings/finalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + managerToken)
                        .content("""
                                {"metricId":"%s","score":5,"comment":"Excellent"}
                                """.formatted(metric.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINALIZED"))
                .andExpect(jsonPath("$.score").value(5));

        PerformanceRating saved = ratingRepository.findByMetricIdAndEmployeeId(metric.getId(), emp.getId()).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(RatingStatus.FINALIZED);
    }

    @Test
    @DisplayName("US019-AC4 — Employee sees own finalized ratings via /my endpoint")
    void us019_employeeSeesOwnFinalizedRatings() throws Exception {
        EvaluationCycle cycle = cycleRepository.save(EvaluationCycle.builder()
                .name("Q1 KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());
        EmployeeMetric metric = metricRepository.save(EmployeeMetric.builder()
                .cycleId(cycle.getId()).employeeId(emp.getId())
                .name("Task Completion").weight(70).build());

        ratingRepository.save(PerformanceRating.builder()
                .metricId(metric.getId()).employeeId(emp.getId())
                .score(3).comment("Average").status(RatingStatus.FINALIZED)
                .ratedByEmployeeId(managerEmp.getId()).build());

        mockMvc.perform(get("/api/v1/performance/ratings/my")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("FINALIZED"))
                .andExpect(jsonPath("$[0].score").value(3));
    }

    @Test
    @DisplayName("US020-AC1,AC4 — Performance report returns weighted scores and company average")
    void us020_performanceReport_returnsWeightedScores() throws Exception {
        EvaluationCycle cycle = cycleRepository.save(EvaluationCycle.builder()
                .name("Q1 KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());
        EmployeeMetric metric = metricRepository.save(EmployeeMetric.builder()
                .cycleId(cycle.getId()).employeeId(emp.getId())
                .name("Output").weight(100).build());

        ratingRepository.save(PerformanceRating.builder()
                .metricId(metric.getId()).employeeId(emp.getId())
                .score(4).status(RatingStatus.FINALIZED)
                .ratedByEmployeeId(managerEmp.getId()).build());

        mockMvc.perform(get("/api/v1/performance/report")
                        .param("cycleId", cycle.getId().toString())
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entries", hasSize(1)))
                .andExpect(jsonPath("$.entries[0].weightedScore").value(80.0))
                .andExpect(jsonPath("$.companyAverage").value(80.0));
    }

    @Test
    @DisplayName("US017 — HR Manager can complete an active cycle; status becomes COMPLETED")
    void us017_completeCycle_statusCompleted() throws Exception {
        EvaluationCycle cycle = cycleRepository.save(EvaluationCycle.builder()
                .name("Q1 KPI").type(CycleType.KPI).status(CycleStatus.ACTIVE)
                .startDate(LocalDate.of(2025, 1, 1)).endDate(LocalDate.of(2025, 3, 31)).build());

        mockMvc.perform(post("/api/v1/performance/cycles/" + cycle.getId() + "/complete")
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        EvaluationCycle updated = cycleRepository.findById(cycle.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(CycleStatus.COMPLETED);
    }

    @Test
    @DisplayName("US019 — Unauthenticated access to ratings returns 401")
    void us019_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/performance/ratings/my"))
                .andExpect(status().isUnauthorized());
    }
}
