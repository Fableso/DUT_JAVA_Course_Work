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

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmployeeProfileIntegrationTest extends IntegrationTestBase {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private PositionRepository positionRepository;
    @Autowired private EmployeeChangeHistoryRepository historyRepository;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String hrToken;
    private String employeeToken;      
    private String otherEmployeeToken; 
    private String deptManagerToken;

    private String employeeId;         
    private String deptId;
    private String dept2Id;
    private String posId;
    private String pos2Id;

    private User linkedUser;

    @BeforeEach
    void setUp() {
        historyRepository.deleteAll();
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
        positionRepository.deleteAll();

        User admin = UserFixtures.persistUser(userRepository, "admin_prof@test.com", "Admin123", Role.ADMIN, passwordEncoder);
        adminToken = "Bearer " + jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        User hr = UserFixtures.persistUser(userRepository, "hr_prof@test.com", "Hr12345", Role.HR_MANAGER, passwordEncoder);
        hrToken = "Bearer " + jwtUtil.generateToken(hr.getId(), hr.getEmail(), hr.getRole());

        User deptMgr = UserFixtures.persistUser(userRepository, "dm_prof@test.com", "Dm12345", Role.DEPT_MANAGER, passwordEncoder);
        deptManagerToken = "Bearer " + jwtUtil.generateToken(deptMgr.getId(), deptMgr.getEmail(), deptMgr.getRole());

        linkedUser = UserFixtures.persistUser(userRepository, "emp_prof@test.com", "Emp12345", Role.EMPLOYEE, passwordEncoder);
        employeeToken = "Bearer " + jwtUtil.generateToken(linkedUser.getId(), linkedUser.getEmail(), linkedUser.getRole());

        User otherUser = UserFixtures.persistUser(userRepository, "other_prof@test.com", "Other123", Role.EMPLOYEE, passwordEncoder);
        otherEmployeeToken = "Bearer " + jwtUtil.generateToken(otherUser.getId(), otherUser.getEmail(), otherUser.getRole());

        Department dept = EmployeeFixtures.persistDepartment(departmentRepository, "Engineering");
        deptId = dept.getId().toString();
        Department dept2 = EmployeeFixtures.persistDepartment(departmentRepository, "Marketing");
        dept2Id = dept2.getId().toString();

        Position pos = EmployeeFixtures.persistPosition(positionRepository, "Developer");
        posId = pos.getId().toString();
        Position pos2 = EmployeeFixtures.persistPosition(positionRepository, "Manager");
        pos2Id = pos2.getId().toString();

        Employee emp = Employee.builder()
                .employeeNumber("EMP-00001")
                .firstName("Іван")
                .lastName("Петренко")
                .middleName("Олексійович")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender("MALE")
                .email("emp_prof@test.com")
                .phone("+380671234567")
                .address("Київ, вул. Хрещатик 1")
                .taxId("1234567890")
                .passportNumber("AA123456")
                .departmentId(dept.getId())
                .positionId(pos.getId())
                .userId(linkedUser.getId())
                .hireDate(LocalDate.now())
                .employmentType(EmploymentType.FULL_TIME)
                .salary(java.math.BigDecimal.valueOf(50000))
                .active(true)
                .build();
        emp = employeeRepository.save(emp);
        employeeId = emp.getId().toString();
    }

    @Test
    @DisplayName("AC1 — GET /api/v1/employees/{id} returns full profile (admin)")
    void ac1_getProfile_asAdmin_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/employees/" + employeeId)
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employeeId))
                .andExpect(jsonPath("$.employeeNumber").value("EMP-00001"))
                .andExpect(jsonPath("$.firstName").value("Іван"))
                .andExpect(jsonPath("$.lastName").value("Петренко"))
                .andExpect(jsonPath("$.fullName").value("Петренко Іван Олексійович"))
                .andExpect(jsonPath("$.email").value("emp_prof@test.com"))
                .andExpect(jsonPath("$.phone").value("+380671234567"))
                .andExpect(jsonPath("$.departmentName").value("Engineering"))
                .andExpect(jsonPath("$.positionTitle").value("Developer"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("AC1 — GET /api/v1/employees/{id} returns profile for own employee account")
    void ac1_getProfile_asEmployee_ownProfile_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/employees/" + employeeId)
                        .header("Authorization", employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employeeId));
    }

    @Test
    @DisplayName("AC1 — GET /api/v1/employees/{id} returns 404 for non-existent employee")
    void ac1_getProfile_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/employees/00000000-0000-0000-0000-000000000000")
                        .header("Authorization", adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("AC2 — PUT /api/v1/employees/{id} updates fields as admin, returns 200")
    void ac2_updateEmployee_asAdmin_returns200() throws Exception {
        String body = """
                {
                  "firstName": "Петро",
                  "lastName": "Іваненко",
                  "middleName": "Миколайович",
                  "dateOfBirth": "1985-03-20",
                  "gender": "MALE",
                  "phone": "+380509876543",
                  "address": "Львів",
                  "departmentId": "%s",
                  "positionId": "%s",
                  "hireDate": "%s",
                  "employmentType": "PART_TIME",
                  "salary": 60000
                }
                """.formatted(deptId, posId, LocalDate.now().toString());

        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Петро"))
                .andExpect(jsonPath("$.lastName").value("Іваненко"))
                .andExpect(jsonPath("$.phone").value("+380509876543"))
                .andExpect(jsonPath("$.employmentType").value("PART_TIME"));
    }

    @Test
    @DisplayName("AC2 — PUT /api/v1/employees/{id} updates fields as HR manager, returns 200")
    void ac2_updateEmployee_asHr_returns200() throws Exception {
        String body = """
                {
                  "firstName": "Оксана",
                  "lastName": "Коваль",
                  "middleName": "Вікторівна",
                  "dateOfBirth": "1992-07-10",
                  "gender": "FEMALE",
                  "phone": "+380671234567",
                  "address": "Одеса",
                  "departmentId": "%s",
                  "positionId": "%s",
                  "hireDate": "%s",
                  "employmentType": "FULL_TIME",
                  "salary": 55000
                }
                """.formatted(deptId, posId, LocalDate.now().toString());

        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                        .header("Authorization", hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Оксана"));
    }

    @Test
    @DisplayName("AC2 — PUT /api/v1/employees/{id} as EMPLOYEE returns 403")
    void ac2_updateEmployee_asEmployee_returns403() throws Exception {
        String body = """
                {
                  "firstName": "Хакер",
                  "lastName": "Іваненко",
                  "middleName": "",
                  "dateOfBirth": "1990-05-15",
                  "gender": "MALE",
                  "phone": "+380671234567",
                  "address": "Київ",
                  "departmentId": "%s",
                  "positionId": "%s",
                  "hireDate": "%s",
                  "employmentType": "FULL_TIME",
                  "salary": 99999
                }
                """.formatted(deptId, posId, LocalDate.now().toString());

        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC3 — PUT changing department creates history entry visible in GET /history")
    void ac3_updateDept_recordsHistory() throws Exception {

        String body = """
                {
                  "firstName": "Іван",
                  "lastName": "Петренко",
                  "middleName": "Олексійович",
                  "dateOfBirth": "1990-05-15",
                  "gender": "MALE",
                  "phone": "+380671234567",
                  "address": "Київ",
                  "departmentId": "%s",
                  "positionId": "%s",
                  "hireDate": "%s",
                  "employmentType": "FULL_TIME",
                  "salary": 50000
                }
                """.formatted(dept2Id, posId, LocalDate.now().toString());

        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employees/" + employeeId + "/history")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].fieldName").value("departmentId"))
                .andExpect(jsonPath("$[0].oldLabel").value("Engineering"))
                .andExpect(jsonPath("$[0].newLabel").value("Marketing"));

        assertThat(historyRepository.count()).isGreaterThanOrEqualTo(1);
    }

    @Test
    @DisplayName("AC3 — PUT changing position creates history entry visible in GET /history")
    void ac3_updatePosition_recordsHistory() throws Exception {
        String body = """
                {
                  "firstName": "Іван",
                  "lastName": "Петренко",
                  "middleName": "Олексійович",
                  "dateOfBirth": "1990-05-15",
                  "gender": "MALE",
                  "phone": "+380671234567",
                  "address": "Київ",
                  "departmentId": "%s",
                  "positionId": "%s",
                  "hireDate": "%s",
                  "employmentType": "FULL_TIME",
                  "salary": 50000
                }
                """.formatted(deptId, pos2Id, LocalDate.now().toString());

        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employees/" + employeeId + "/history")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fieldName").value("positionId"))
                .andExpect(jsonPath("$[0].oldLabel").value("Developer"))
                .andExpect(jsonPath("$[0].newLabel").value("Manager"));
    }

    @Test
    @DisplayName("AC3 — GET /history as EMPLOYEE returns 403")
    void ac3_getHistory_asEmployee_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/employees/" + employeeId + "/history")
                        .header("Authorization", employeeToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC4 — PATCH /api/v1/employees/{id}/contacts as own employee returns 200")
    void ac4_patchContacts_asOwnEmployee_returns200() throws Exception {
        String body = """
                {
                  "phone": "+380671111111",
                  "address": "Харків, вул. Сумська 10"
                }
                """;

        mockMvc.perform(patch("/api/v1/employees/" + employeeId + "/contacts")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("+380671111111"))
                .andExpect(jsonPath("$.address").value("Харків, вул. Сумська 10"));
    }

    @Test
    @DisplayName("AC4 — PATCH /api/v1/employees/{id}/contacts as OTHER employee returns 403")
    void ac4_patchContacts_asOtherEmployee_returns403() throws Exception {
        String body = """
                {
                  "phone": "+380672222222",
                  "address": "Дніпро"
                }
                """;

        mockMvc.perform(patch("/api/v1/employees/" + employeeId + "/contacts")
                        .header("Authorization", otherEmployeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC4 — PATCH /contacts as admin updates any employee's contacts")
    void ac4_patchContacts_asAdmin_returns200() throws Exception {
        String body = """
                {
                  "phone": "+380673333333",
                  "address": "Запоріжжя"
                }
                """;

        mockMvc.perform(patch("/api/v1/employees/" + employeeId + "/contacts")
                        .header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("+380673333333"));
    }

    @Test
    @DisplayName("AC4 — PATCH /contacts with invalid phone returns 400")
    void ac4_patchContacts_invalidPhone_returns400() throws Exception {
        String body = """
                {
                  "phone": "not-a-phone",
                  "address": "Київ"
                }
                """;

        mockMvc.perform(patch("/api/v1/employees/" + employeeId + "/contacts")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC5 — GET /api/v1/employees/{id} as DEPT_MANAGER returns 200")
    void ac5_getProfile_asDeptManager_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/employees/" + employeeId)
                        .header("Authorization", deptManagerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employeeId));
    }

    @Test
    @DisplayName("AC5 — PUT /api/v1/employees/{id} as DEPT_MANAGER returns 403")
    void ac5_updateEmployee_asDeptManager_returns403() throws Exception {
        String body = """
                {
                  "firstName": "Іван",
                  "lastName": "Петренко",
                  "middleName": "Олексійович",
                  "dateOfBirth": "1990-05-15",
                  "gender": "MALE",
                  "phone": "+380671234567",
                  "address": "Київ",
                  "departmentId": "%s",
                  "positionId": "%s",
                  "hireDate": "%s",
                  "employmentType": "FULL_TIME",
                  "salary": 50000
                }
                """.formatted(deptId, posId, LocalDate.now().toString());

        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                        .header("Authorization", deptManagerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC6 — GET /api/v1/employees/{id} without token returns 401")
    void ac6_getProfile_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/employees/" + employeeId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC6 — PUT /api/v1/employees/{id} without token returns 401")
    void ac6_updateEmployee_unauthenticated_returns401() throws Exception {
        mockMvc.perform(put("/api/v1/employees/" + employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC6 — PATCH /api/v1/employees/{id}/contacts without token returns 401")
    void ac6_patchContacts_unauthenticated_returns401() throws Exception {
        mockMvc.perform(patch("/api/v1/employees/" + employeeId + "/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
