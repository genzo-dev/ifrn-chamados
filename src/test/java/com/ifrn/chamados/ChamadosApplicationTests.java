package com.ifrn.chamados;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.crypto.spec.SecretKeySpec;
import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "JWT_SECRET=" + ChamadosApplicationTests.TEST_KEY,
        "JWT_EXPIRATION_SECONDS=900",
        "ADMIN_SEED_EMAIL=integration-admin@chamados.test",
        "ADMIN_SEED_PASSWORD=integration-test-only"
})
@AutoConfigureMockMvc
class ChamadosApplicationTests {

    static final String TEST_KEY = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";
    private static final String PASSWORD = "fixture-password";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;
    @Autowired PasswordEncoder passwordEncoder;

    private String suffix;
    private String admin;
    private long firstCategory;
    private long secondCategory;
    private User requester;
    private User otherRequester;
    private User technician;
    private User otherTechnician;

    @BeforeEach
    void setUp() throws Exception {
        suffix = UUID.randomUUID().toString().substring(0, 6);
        admin = login("integration-admin@chamados.test", "integration-test-only");
        // Use separate seeded sectors and distinct categories to isolate each test's ticket filters.
        firstCategory = category("Primeira", 1);
        secondCategory = category("Segunda", 2);
        requester = register("r");
        otherRequester = register("s");
        technician = technician("t", 1);
        otherTechnician = technician("u", 2);
    }

    @Test
    void authenticatesAndKeepsRegistrationRoleAndPasswordUnderServerControl() throws Exception {
        mvc.perform(get("/ticket")).andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        mvc.perform(bearer(get("/ticket"), "invalid"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        request(get("/.well-known/oauth-protected-resource"), null, null, 401);
        request(post("/logout"), null, null, 401);
        mvc.perform(bearer(get("/v3/api-docs"), admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
                .andExpect(jsonPath("$.paths['/auth/login'].post.security").isEmpty());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(Map.of("email", requester.email(), "password", "wrong"))))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        JsonNode account = request(post("/auth/registrar"), null, Map.of(
                "name", "Perfil controlado",
                "email", "FORCED-" + suffix + "@chamados.test",
                "registrationNumber", suffix + "f",
                "password", PASSWORD,
                "userType", "ADMIN",
                "departmentId", 1,
                "id", 987654L), 201);
        assertThat(account.get("userType").asString()).isEqualTo("SOLICITANTE");
        assertThat(account.get("departmentId").isNull()).isTrue();
        assertThat(account.has("password")).isFalse();
        assertThat(account.get("id").asLong()).isNotEqualTo(987654L);
        assertThat(account.get("email").asString()).isEqualTo("forced-" + suffix + "@chamados.test");
        String hash = jdbc.queryForObject("SELECT password FROM users WHERE id = ?", String.class,
                account.get("id").asLong());
        assertThat(hash).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, hash)).isTrue();

        mvc.perform(bearer(get("/category"), requester.token())).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(bearer(head("/ticket/{id}", openTicket(requester, firstCategory)), technician.token()))
                .andExpect(status().isForbidden());
        mvc.perform(bearer(get("/ticket"), expiredToken(requester))).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        request(post("/auth/login"), null, Map.of("email", "jose.aluno@escolar.ifrn.edu.br",
                "password", PASSWORD), 401);
    }

    @Test
    void scopesListsAndUsesAuthenticatedActorThroughResolution() throws Exception {
        long ticketId = openTicket(requester, firstCategory);
        long otherTicketId = openTicket(otherRequester, secondCategory);
        assertThat(ticketIds(request(get("/ticket").param("categoriaId", String.valueOf(firstCategory)),
                requester.token(), null, 200))).containsExactly(ticketId);
        assertThat(ticketIds(request(get("/ticket").param("solicitanteId", String.valueOf(otherRequester.id())),
                requester.token(), null, 200))).isEmpty();
        assertThat(ticketIds(request(get("/ticket").param("setorId", "2"), technician.token(), null, 200))).isEmpty();
        assertThat(ticketIds(request(get("/ticket").param("categoriaId", String.valueOf(secondCategory)),
                admin, null, 200))).containsExactly(otherTicketId);

        mvc.perform(bearer(get("/ticket/{id}", ticketId), otherRequester.token())).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        request(get("/ticket/{id}", ticketId), admin, null, 403);
        request(get("/ticket/{id}", 999999999L), requester.token(), null, 404);
        request(post("/ticket/{id}/interaction", ticketId), otherRequester.token(), Map.of(
                "text", "Autor informado não concede acesso", "authorId", requester.id()), 403);
        request(post("/ticket/{id}/interaction", ticketId), technician.token(), Map.of("text", "Ainda sem atribuição"), 403);
        request(patch("/ticket/{id}/assign", ticketId), otherTechnician.token(), null, 403);

        JsonNode assignment = request(patch("/ticket/{id}/assign", ticketId), technician.token(),
                Map.of("technicianId", otherTechnician.id()), 200);
        assertThat(assignment.get("technicianId").asLong()).isEqualTo(technician.id());
        assertThat(assignment.get("categoryName").asString()).isEqualTo("Primeira " + suffix);
        assertThat(assignment.get("status").asString()).isEqualTo("EM_ATENDIMENTO");
        request(patch("/ticket/{id}/resolve", ticketId), otherTechnician.token(), Map.of("solution", "X"), 403);

        JsonNode message = request(post("/ticket/{id}/interaction", ticketId), technician.token(),
                Map.of("text", "Em análise", "authorId", otherTechnician.id()), 201);
        assertThat(message.get("authorId").asLong()).isEqualTo(technician.id());
        JsonNode resolved = request(patch("/ticket/{id}/resolve", ticketId), technician.token(),
                Map.of("solution", "Acesso restaurado"), 200);
        assertThat(resolved.get("status").asString()).isEqualTo("RESOLVIDO");
        assertThat(resolved.get("closingDate").isNull()).isFalse();
        request(post("/ticket/{id}/interaction", ticketId), requester.token(), Map.of("text", "Concluído"), 409);

        JsonNode detail = request(get("/ticket/{id}", ticketId), requester.token(), null, 200);
        assertThat(detail.get("interactions").get(0).get("authorName").asString()).isEqualTo("Técnico t");
        assertThat(detail.get("solution").asString()).isEqualTo("Acesso restaurado");
        assertThat(detail.toString()).doesNotContain("password");
    }

    @Test
    void preservesCancellationAndRejectsInvalidPayloads() throws Exception {
        long id = openTicket(requester, firstCategory);
        request(patch("/ticket/{id}/cancel", id), otherRequester.token(), null, 403);
        request(post("/ticket"), requester.token(), Map.of("categoryId", firstCategory), 400);
        JsonNode cancelled = request(patch("/ticket/{id}/cancel", id), requester.token(), null, 200);
        assertThat(cancelled.get("status").asString()).isEqualTo("CANCELADO");
        request(patch("/ticket/{id}/assign", id), technician.token(), null, 409);
        request(patch("/ticket/{id}/cancel", id), requester.token(), null, 409);
        request(post("/ticket/{id}/interaction", id), requester.token(), Map.of("text", "Novo texto"), 409);
    }

    @Test
    void requeuesOnDepartmentChangesAndDeactivationAndKeepsResolvedAssignments() throws Exception {
        long resolved = openTicket(requester, firstCategory);
        request(patch("/ticket/{id}/assign", resolved), technician.token(), null, 200);
        request(patch("/ticket/{id}/resolve", resolved), technician.token(), Map.of("solution", "Resolvido"), 200);

        long transferredCategory = openTicket(requester, firstCategory);
        request(patch("/ticket/{id}/assign", transferredCategory), technician.token(), null, 200);
        JsonNode category = request(put("/category/{id}", firstCategory), admin,
                Map.of("name", "Transferida " + suffix, "description", "Descrição " + suffix, "departmentId", 2), 200);
        assertThat(category.get("department_id").asLong()).isEqualTo(2);
        assertOpenWithoutTechnician(transferredCategory);

        request(patch("/ticket/{id}/assign", transferredCategory), otherTechnician.token(), null, 200);
        JsonNode moved = request(put("/user/{id}", otherTechnician.id()), admin, Map.of("departmentId", 1), 200);
        assertThat(moved.get("name").asString()).isEqualTo("Técnico u");
        assertThat(moved.get("email").asString()).isEqualTo(otherTechnician.email());
        assertOpenWithoutTechnician(transferredCategory);
        request(patch("/ticket/{id}/assign", transferredCategory), otherTechnician.token(), null, 403);

        long pending = openTicket(requester, category("Pendente", 1));
        request(patch("/ticket/{id}/assign", pending), technician.token(), null, 200);
        JsonNode deactivated = request(patch("/user/{id}/deactivate", technician.id()), admin, null, 200);
        assertThat(deactivated.get("active").asBoolean()).isFalse();
        assertOpenWithoutTechnician(pending);
        assertThat(request(get("/ticket/{id}", resolved), requester.token(), null, 200)
                .get("technicianId").asLong()).isEqualTo(technician.id());
        request(get("/ticket"), technician.token(), null, 401);
        request(post("/auth/login"), null, Map.of("email", technician.email(), "password", PASSWORD), 401);
    }

    @Test
    void updatesCredentialsAndAllowsOnlyOneConcurrentAssignment() throws Exception {
        User second = technician("v", 1);
        request(put("/user/{id}", second.id()), admin, Map.of("password", "new-fixture-password"), 200);
        request(get("/ticket"), second.token(), null, 401);
        String token = login(second.email(), "new-fixture-password");
        long id = openTicket(requester, firstCategory);
        CyclicBarrier start = new CyclicBarrier(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(assignAtBarrier(id, technician.token(), start));
            var other = executor.submit(assignAtBarrier(id, token, start));
            assertThat(new int[]{first.get(15, TimeUnit.SECONDS), other.get(15, TimeUnit.SECONDS)})
                    .containsExactlyInAnyOrder(200, 409);
        }
    }

    @Test
    void migratesExistingTicketsAndUsersFromV1AndV2() {
        String schema = "migration_" + suffix;
        try {
            Flyway.configure().dataSource(dataSource).defaultSchema(schema).target("2").load().migrate();
            String insert = """
                    INSERT INTO %s.ticket (title, description, location, priority, status, opening_date,
                        requester_id, category_id, technician_id) VALUES ('V1', 'V1', 'V1', ?, ?, now(), 3, 1, ?)
                    """.formatted(schema);
            jdbc.update(insert, "URGENTE", "EM_ANDAMENTO", 1);
            jdbc.update(insert, "MEDIA", "CANCELADO", null);
            jdbc.update("INSERT INTO " + schema + ".interaction (ticket_id, author_id, text, date_time)"
                    + " VALUES (2, 3, 'Histórico antigo', now())");

            Flyway.configure().dataSource(dataSource).defaultSchema(schema).load().migrate();
            assertThat(jdbc.queryForList("SELECT status FROM " + schema + ".ticket ORDER BY id", String.class))
                    .containsExactly("EM_ATENDIMENTO", "CANCELADO");
            assertThat(jdbc.queryForObject("SELECT priority FROM " + schema + ".ticket WHERE id=1", String.class))
                    .isEqualTo("ALTA");
            assertThat(jdbc.queryForObject("SELECT text FROM " + schema + ".interaction WHERE id=1", String.class))
                    .isEqualTo("Histórico antigo");
            assertThat(jdbc.queryForObject("SELECT count(*) FROM " + schema + ".users WHERE password IS NULL", Long.class))
                    .isEqualTo(4L);
        } finally {
            jdbc.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }

    private Callable<Integer> assignAtBarrier(long id, String token, CyclicBarrier barrier) {
        return () -> {
            barrier.await(10, TimeUnit.SECONDS);
            return mvc.perform(bearer(patch("/ticket/{id}/assign", id), token)).andReturn().getResponse().getStatus();
        };
    }

    private String expiredToken(User user) {
        var key = new SecretKeySpec(Base64.getDecoder().decode(TEST_KEY), "HmacSHA256");
        var encoder = NimbusJwtEncoder.withSecretKey(key).algorithm(MacAlgorithm.HS256).build();
        Instant past = Instant.now().minusSeconds(3600);
        JwtClaimsSet claims = JwtClaimsSet.builder().subject(user.email()).issuedAt(past.minusSeconds(3600))
                .expiresAt(past).claim("role", "SOLICITANTE").claim("uid", user.id()).claim("ver", 0L).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    private long category(String name, int department) throws Exception {
        return request(post("/category"), admin, Map.of("name", name + " " + suffix,
                "description", "Descrição " + name + " " + suffix, "department_id", department), 201).get("id").asLong();
    }

    private User register(String letter) throws Exception {
        String email = letter + "-" + suffix + "@chamados.test";
        JsonNode result = request(post("/auth/registrar"), null,
                Map.of("name", "Solicitante " + letter, "email", email, "registrationNumber", suffix + letter,
                        "password", PASSWORD), 201);
        return new User(result.get("id").asLong(), email, login(email, PASSWORD));
    }

    private User technician(String letter, int department) throws Exception {
        String email = letter + "-" + suffix + "@chamados.test";
        JsonNode result = request(post("/user"), admin, Map.of("name", "Técnico " + letter, "email", email,
                "registrationNumber", suffix + letter, "password", PASSWORD, "departmentId", department), 201);
        return new User(result.get("id").asLong(), email, login(email, PASSWORD));
    }

    private String login(String email, String password) throws Exception {
        return request(post("/auth/login"), null, Map.of("email", email, "password", password), 200)
                .get("token").asString();
    }

    private long openTicket(User user, long category) throws Exception {
        JsonNode created = request(post("/ticket"), user.token(), Map.of("title", "Conexão indisponível",
                "description", "Falha no Wi-Fi", "location", "Laboratório", "categoryId", category,
                "requesterId", 987654L, "status", "RESOLVIDO"), 201);
        assertThat(created.get("status").asString()).isEqualTo("ABERTO");
        assertThat(created.get("priority").asString()).isEqualTo("MEDIA");
        assertThat(created.get("requesterId").asLong()).isEqualTo(user.id());
        return created.get("id").asLong();
    }

    private void assertOpenWithoutTechnician(long ticketId) throws Exception {
        JsonNode open = request(get("/ticket/{id}", ticketId), requester.token(), null, 200);
        assertThat(open.get("status").asString()).isEqualTo("ABERTO");
        assertThat(open.get("technicianId").isNull()).isTrue();
    }

    private Iterable<Long> ticketIds(JsonNode page) {
        return page.get("content").valueStream().map(node -> node.get("id").asLong()).toList();
    }

    private MockHttpServletRequestBuilder bearer(MockHttpServletRequestBuilder request, String token) {
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private JsonNode request(MockHttpServletRequestBuilder request, String token, Map<String, ?> body, int expected)
            throws Exception {
        if (token != null) {
            bearer(request, token);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body));
        }
        return json.readTree(mvc.perform(request).andExpect(status().is(expected)).andReturn().getResponse()
                .getContentAsString(StandardCharsets.UTF_8));
    }

    private record User(long id, String email, String token) {}
}
