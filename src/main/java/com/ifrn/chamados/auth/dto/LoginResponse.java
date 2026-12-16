package com.ifrn.chamados.auth.dto;

public record LoginResponse(String token, String tokenType, long expiresIn) {}
