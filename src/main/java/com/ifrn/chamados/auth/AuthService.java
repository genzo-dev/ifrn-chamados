package com.ifrn.chamados.auth;

import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.ifrn.chamados.auth.dto.LoginRequest;
import com.ifrn.chamados.auth.dto.LoginResponse;
import com.ifrn.chamados.users.Users;

import lombok.RequiredArgsConstructor;

@Service
@Profile("!legacy-requester")
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        if (Passwords.exceedsBCryptLimit(request.password())) {
            throw new BadCredentialsException("Credenciais inválidas.");
        }
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        return jwtService.issue((Users) authentication.getPrincipal());
    }
}
