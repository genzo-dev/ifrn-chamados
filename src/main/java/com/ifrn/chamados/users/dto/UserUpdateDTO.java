package com.ifrn.chamados.users.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UserUpdateDTO(
    @Pattern(regexp = "(?s).*\\S.*", message = "O nome não pode ser vazio")
    @Size(max = 255) String name,
    @Email @Size(min = 1, max = 255) String email,
    @Positive Long departmentId,
    String password
) {}
