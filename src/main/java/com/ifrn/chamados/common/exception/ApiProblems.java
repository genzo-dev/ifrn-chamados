package com.ifrn.chamados.common.exception;

import java.net.URI;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

import jakarta.servlet.http.HttpServletRequest;

public final class ApiProblems {
    private static final URI DEFAULT_TYPE = URI.create("about:blank");

    private ApiProblems() {}

    public static ProblemDetail create(ApiErrorCode code, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(code.getStatus()), detail);
        problem.setType(DEFAULT_TYPE);
        problem.setTitle(code.getTitle());
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("code", code.name());
        return problem;
    }
}
