package com.ifrn.chamados.users.dto;

import com.ifrn.chamados.common.enums.UserType;

public record UserResponseDTO(
    Long id,
    String name,
    String email,
    String registrationNumber,
    UserType userType,
    Long departmentId,
    boolean active
) {}
