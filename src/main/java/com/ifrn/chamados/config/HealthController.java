package com.ifrn.chamados.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final String environment;

    public HealthController(@Value("${app.environment}") String environment) {
        this.environment = environment;
    }

    @GetMapping("/")
    public HealthResponse home() {
        return new HealthResponse("UP", environment);
    }

    public record HealthResponse(String status, String environment) {}
}
