package com.hrms.employee.service.mapper;

import com.hrms.employee.domain.model.Position;
import com.hrms.employee.service.dto.PositionRequest;
import com.hrms.employee.service.dto.PositionResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PositionMapper {

    Position toEntity(PositionRequest request);

    @Mapping(target = "employeeCount", constant = "0")
    PositionResponse toResponse(Position position);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(PositionRequest request, @MappingTarget Position position);
}
