package com.ifrn.chamados;

import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChamadosApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(ChamadosApplication.class);
        if (new DefaultApplicationArguments(args).containsOption("provision-legacy-requester")) {
            application.setWebApplicationType(WebApplicationType.NONE);
            application.setAdditionalProfiles("legacy-requester");
            SpringApplication.exit(application.run(args));
            return;
        }

        application.run(args);
    }
}
