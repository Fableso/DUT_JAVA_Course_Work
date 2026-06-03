package com.hrms.auth.service.mapper;

import com.hrms.auth.domain.model.User;
import com.hrms.auth.service.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "active", source = "active")
    UserResponse toResponse(User user);
}
