package com.ifrn.chamados.auth;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ifrn.chamados.auth.dto.LoginRequest;
import com.ifrn.chamados.auth.dto.LoginResponse;
import com.ifrn.chamados.auth.dto.RegisterRequest;
import com.ifrn.chamados.users.UsersService;
import com.ifrn.chamados.users.dto.UserResponseDTO;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@Profile("!legacy-requester")
@RequiredArgsConstructor
@SecurityRequirements
public class AuthController {
    private final AuthService authService;
    private final UsersService usersService;

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO register(@Valid @RequestBody RegisterRequest request) {
        return usersService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
