package com.findback.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Integration tests run against the Docker Compose PostgreSQL
 * (run "docker compose up -d" first) in a separate database, so the
 * development data is never touched. The database is created if missing.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class AbstractApiTest {

    private static final String HOST_URL =
            System.getenv().getOrDefault("TEST_DB_HOST_URL",
                    "jdbc:postgresql://localhost:5434/");
    private static final String TEST_DB = "findback_test";
    private static final String USER =
            System.getenv().getOrDefault("DB_USERNAME", "findback");
    private static final String PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "findback");

    static {
        try (Connection c = DriverManager.getConnection(
                HOST_URL + "postgres", USER, PASSWORD);
             Statement s = c.createStatement()) {

            ResultSet rs = s.executeQuery(
                    "select 1 from pg_database where datname = '" + TEST_DB + "'");

            if (!rs.next()) {
                s.execute("create database " + TEST_DB);
            }
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Cannot reach PostgreSQL. Run 'docker compose up -d' in backend/.", e);
        }
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> HOST_URL + TEST_DB);
        registry.add("spring.datasource.username", () -> USER);
        registry.add("spring.datasource.password", () -> PASSWORD);
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void cleanDatabase() {
        jdbc.execute("TRUNCATE claims, items RESTART IDENTITY CASCADE");
        jdbc.execute("ALTER SEQUENCE item_code_seq RESTART");
        jdbc.execute("ALTER SEQUENCE claim_code_seq RESTART");
    }

    protected MvcResult postJson(String url, Object body) throws Exception {
        return mvc.perform(post(url)
                .contentType("application/json")
                .content(json.writeValueAsString(body))).andReturn();
    }

    protected String field(MvcResult result, String path) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), path);
    }

    protected Map<String, Object> item(String type, String name,
            String category, String location, String date) {
        return Map.of("type", type, "name", name, "category", category,
                "location", location, "eventDate", date,
                "description", "some description", "contact", "secret@mail.com");
    }

    // Registers an item and returns its code.
    protected String createItem(String type, String name, String category,
            String location, String date) throws Exception {
        MvcResult r = postJson("/api/items", item(type, name, category, location, date));
        return field(r, "$.code");
    }

    protected Map<String, Object> claim(String itemCode) {
        return Map.of("itemCode", itemCode, "claimantName", "Amy",
                "claimantContact", "amy@mail.com", "proofDescription", "cracked screen");
    }
}
