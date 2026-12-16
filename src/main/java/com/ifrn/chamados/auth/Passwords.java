package com.ifrn.chamados.auth;

import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ifrn.chamados.common.exception.BadRequestException;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class Passwords {
    private final PasswordEncoder passwordEncoder;

    public String hash(String password) {
        if (password == null || password.isBlank() || exceedsBCryptLimit(password)) {
            throw new BadRequestException("Informe uma senha não vazia de até 72 bytes em UTF-8.");
        }
        return passwordEncoder.encode(password);
    }

    static boolean exceedsBCryptLimit(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > 72;
    }
}
