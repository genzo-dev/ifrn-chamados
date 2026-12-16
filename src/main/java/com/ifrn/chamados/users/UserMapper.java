package com.ifrn.chamados.users;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.ifrn.chamados.auth.dto.RegisterRequest;
import com.ifrn.chamados.users.dto.UserCreateDTO;
import com.ifrn.chamados.users.dto.UserResponseDTO;
import com.ifrn.chamados.users.dto.UserUpdateDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "userType", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "credentialVersion", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    Users toEntity(RegisterRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "userType", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "credentialVersion", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    Users toEntity(UserCreateDTO request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "registrationNumber", ignore = true)
    @Mapping(target = "userType", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "credentialVersion", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    void update(UserUpdateDTO request, @MappingTarget Users user);

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "active", source = "enabled")
    UserResponseDTO toResponse(Users user);
}
