package com.ifrn.chamados.auth;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.HEAD;
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.http.HttpMethod.POST;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.DispatcherType;

@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class SecurityConfig {

    private static final List<String> DOCUMENTATION_PATHS = List.of(
            "/docs", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/swagger-config", "/v3/api-docs.yaml");

    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Profile("!legacy-requester")
    AuthenticationManager authenticationManager(AccountDetailsService accounts, BCryptPasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(accounts);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    @Profile("!legacy-requester")
    SecurityFilterChain apiSecurity(HttpSecurity http, JwtService jwt, SecurityErrors errors) throws Exception {
        var paths = PathPatternRequestMatcher.withDefaults();
        var publicEndpoints = new ArrayList<RequestMatcher>();
        publicEndpoints.add(paths.matcher(POST, "/auth/registrar"));
        publicEndpoints.add(paths.matcher(POST, "/auth/login"));
        for (String path : DOCUMENTATION_PATHS) {
            publicEndpoints.add(paths.matcher(GET, path));
            publicEndpoints.add(paths.matcher(HEAD, path));
        }
        var publicRequests = new OrRequestMatcher(publicEndpoints);

        var converter = new BearerTokenAuthenticationConverter();
        var provider = new JwtAuthenticationProvider(jwt.decoder());
        provider.setJwtAuthenticationConverter(jwt::authenticate);
        var bearer = new BearerTokenAuthenticationFilter(new ProviderManager(provider),
                request -> publicRequests.matches(request) ? null : converter.convert(request));
        bearer.setAuthenticationEntryPoint(errors);

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rules -> rules
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(publicRequests).permitAll()
                        .requestMatchers("/department", "/department/**", "/category", "/category/**",
                                "/user", "/user/**").hasRole("ADMIN")
                        .requestMatchers(GET, "/ticket").hasAnyRole("ADMIN", "SOLICITANTE", "TECNICO")
                        .requestMatchers(HEAD, "/ticket").hasAnyRole("ADMIN", "SOLICITANTE", "TECNICO")
                        .requestMatchers(GET, "/ticket/{id}").hasRole("SOLICITANTE")
                        .requestMatchers(HEAD, "/ticket/{id}").hasRole("SOLICITANTE")
                        .requestMatchers(POST, "/ticket").hasRole("SOLICITANTE")
                        .requestMatchers(PATCH, "/ticket/{id}/cancel").hasRole("SOLICITANTE")
                        .requestMatchers(PATCH, "/ticket/{id}/assign", "/ticket/{id}/resolve").hasRole("TECNICO")
                        .requestMatchers(POST, "/ticket/{id}/interaction").hasAnyRole("SOLICITANTE", "TECNICO")
                        .anyRequest().authenticated())
                .exceptionHandling(handling -> handling.authenticationEntryPoint(errors).accessDeniedHandler(errors))
                .addFilterBefore(bearer, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
