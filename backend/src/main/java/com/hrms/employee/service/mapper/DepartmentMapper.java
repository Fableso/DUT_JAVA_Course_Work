package com.hrms.employee.service.mapper;

import com.hrms.employee.domain.model.Department;
import com.hrms.employee.service.dto.DepartmentRequest;
import com.hrms.employee.service.dto.DepartmentResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    Department toEntity(DepartmentRequest request);

    @Mapping(target = "employeeCount", constant = "0")
    @Mapping(target = "managerName", ignore = true)
    DepartmentResponse toResponse(Department department);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(DepartmentRequest request, @MappingTarget Department department);
}
