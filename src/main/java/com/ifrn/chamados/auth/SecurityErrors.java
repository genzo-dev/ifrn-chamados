package com.ifrn.chamados.auth;

import java.io.IOException;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.ifrn.chamados.common.exception.ApiErrorCode;
import com.ifrn.chamados.common.exception.ApiProblems;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@Profile("!legacy-requester")
@RequiredArgsConstructor
public class SecurityErrors implements AuthenticationEntryPoint, AccessDeniedHandler {
    private final ObjectMapper json;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
            throws IOException {
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        write(request, response, ApiErrorCode.UNAUTHORIZED, "Informe um token Bearer válido.");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception)
            throws IOException {
        write(request, response, ApiErrorCode.FORBIDDEN, "O perfil autenticado não tem acesso a esta operação.");
    }

    private void write(HttpServletRequest request, HttpServletResponse response, ApiErrorCode code, String detail)
            throws IOException {
        ProblemDetail problem = ApiProblems.create(code, detail, request);
        response.setStatus(problem.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        json.writeValue(response.getOutputStream(), Map.of(
                "type", problem.getType(),
                "title", problem.getTitle(),
                "status", problem.getStatus(),
                "detail", problem.getDetail(),
                "instance", problem.getInstance(),
                "code", code.name()));
    }
}
