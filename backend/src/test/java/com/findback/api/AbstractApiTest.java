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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    private static final String DB_PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "findback");

    static {
        try (Connection c = DriverManager.getConnection(
                HOST_URL + "postgres", USER, DB_PASSWORD);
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
        registry.add("spring.datasource.password", () -> DB_PASSWORD);
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected PasswordEncoder encoder;

    protected static final String ADMIN_EMAIL = "admin@example.com";
    protected static final String ADMIN_PASSWORD = "AdminPass#12345";
    protected static final String PASSWORD = "Password#123";

    // Alice is a normal user, admin is an ADMIN. Created fresh for every test.
    protected String userToken;
    protected String adminToken;

    @BeforeEach
    void cleanDatabaseAndCreateUsers() throws Exception {
        jdbc.execute("TRUNCATE claims, items, users RESTART IDENTITY CASCADE");
        jdbc.execute("ALTER SEQUENCE item_code_seq RESTART");
        jdbc.execute("ALTER SEQUENCE claim_code_seq RESTART");

        userToken = register("alice@example.com", "Alice");

        jdbc.update("insert into users (email, full_name, password_hash, role) "
                        + "values (?, 'Admin', ?, 'ADMIN')",
                ADMIN_EMAIL, encoder.encode(ADMIN_PASSWORD));
        adminToken = login(ADMIN_EMAIL, ADMIN_PASSWORD);
    }

    protected String register(String email, String name) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content(json.writeValueAsString(Map.of("email", email,
                        "fullName", name, "password", PASSWORD)))).andReturn();
        return field(r, "$.token");
    }

    protected String login(String email, String password) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content(json.writeValueAsString(Map.of("email", email,
                        "password", password)))).andReturn();
        return field(r, "$.token");
    }

    // Adds "Authorization: Bearer <token>" when a token is given.
    protected MockHttpServletRequestBuilder as(String token,
            MockHttpServletRequestBuilder request) {
        return token == null ? request
                : request.header("Authorization", "Bearer " + token);
    }

    protected MockHttpServletRequestBuilder getAs(String token, String url) {
        return as(token, get(url));
    }

    protected MockHttpServletRequestBuilder postAs(String token, String url) {
        return as(token, post(url));
    }

    protected MockHttpServletRequestBuilder postJson(String token, String url,
            Object body) throws Exception {
        return as(token, post(url).contentType("application/json")
                .content(body instanceof String s ? s : json.writeValueAsString(body)));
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

    // Registers an item as the given user and returns its code.
    protected String createItem(String token, String type, String name,
            String category, String location, String date) throws Exception {
        MvcResult r = mvc.perform(postJson(token, "/api/items",
                item(type, name, category, location, date))).andReturn();
        return field(r, "$.code");
    }

    protected Map<String, Object> claim(String itemCode) {
        return Map.of("itemCode", itemCode, "claimantName", "Amy",
                "claimantContact", "amy@mail.com", "proofDescription", "cracked screen");
    }
}
