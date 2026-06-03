package com.hrms.fixtures;

import com.hrms.employee.domain.model.Department;
import com.hrms.employee.domain.model.Position;
import com.hrms.employee.repository.DepartmentRepository;
import com.hrms.employee.repository.PositionRepository;

import java.util.UUID;

public class EmployeeFixtures {

    public static Department buildDepartment(String name) {
        return Department.builder()
                .name(name)
                .description("Test description for " + name)
                .managerId(null)
                .build();
    }

    public static Department buildDepartment(String name, UUID managerId) {
        return Department.builder()
                .name(name)
                .description("Test description for " + name)
                .managerId(managerId)
                .build();
    }

    public static Department persistDepartment(DepartmentRepository repo, String name) {
        return repo.save(buildDepartment(name));
    }

    public static String departmentRequestJson(String name) {
        return """
                {
                  "name": "%s",
                  "description": "Test description"
                }
                """.formatted(name);
    }

    public static String departmentRequestJson(String name, String description) {
        return """
                {
                  "name": "%s",
                  "description": "%s"
                }
                """.formatted(name, description);
    }

    public static Position buildPosition(String title) {
        return Position.builder()
                .title(title)
                .description("Test description for " + title)
                .build();
    }

    public static Position persistPosition(PositionRepository repo, String title) {
        return repo.save(buildPosition(title));
    }

    public static String positionRequestJson(String title) {
        return """
                {
                  "title": "%s",
                  "description": "Test description"
                }
                """.formatted(title);
    }

    public static String positionRequestJson(String title, String description) {
        return """
                {
                  "title": "%s",
                  "description": "%s"
                }
                """.formatted(title, description);
    }
}
