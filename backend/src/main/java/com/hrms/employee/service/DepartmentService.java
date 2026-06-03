package com.hrms.employee.service;

import com.hrms.auth.repository.UserRepository;
import com.hrms.employee.domain.model.Department;
import com.hrms.employee.exception.DepartmentHasEmployeesException;
import com.hrms.employee.exception.DepartmentNameAlreadyExistsException;
import com.hrms.employee.exception.DepartmentNotFoundException;
import com.hrms.employee.repository.DepartmentRepository;
import com.hrms.employee.service.dto.DepartmentRequest;
import com.hrms.employee.service.dto.DepartmentResponse;
import com.hrms.employee.service.mapper.DepartmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final DepartmentMapper departmentMapper;
    private final com.hrms.employee.repository.EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll()
                .stream()
                .map(this::enrichWithManagerName)
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(UUID id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(id));
        return enrichWithManagerName(dept);
    }

    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DepartmentNameAlreadyExistsException(request.getName());
        }
        Department saved = departmentRepository.save(departmentMapper.toEntity(request));
        return enrichWithManagerName(saved);
    }

    public DepartmentResponse update(UUID id, DepartmentRequest request) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(id));

        if (!dept.getName().equalsIgnoreCase(request.getName())
                && departmentRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DepartmentNameAlreadyExistsException(request.getName());
        }

        departmentMapper.updateEntity(request, dept);
        return enrichWithManagerName(departmentRepository.save(dept));
    }

    public void delete(UUID id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException(id));

        int employeeCount = employeeRepository.countByDepartmentIdAndActiveTrue(id);
        if (employeeCount > 0) {
            throw new DepartmentHasEmployeesException(dept.getName());
        }

        departmentRepository.delete(dept);
    }

    private DepartmentResponse enrichWithManagerName(Department dept) {
        DepartmentResponse response = departmentMapper.toResponse(dept);
        if (dept.getManagerId() != null) {
            userRepository.findById(dept.getManagerId())
                    .ifPresent(user -> response.setManagerName(user.getEmail()));
        }
        return response;
    }
}
