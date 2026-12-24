package com.findback.api;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthApiTest extends AbstractApiTest {

    @Value("${findback.jwt.secret}")
    private String jwtSecret;

    private Map<String, Object> registration(String email, String password) {
        return Map.of("email", email, "fullName", "Bob Builder", "password", password);
    }

    @Test
    void registrationCreatesAUserAndReturnsAToken() throws Exception {
        mvc.perform(postJson(null, "/api/auth/register",
                        registration("Bob@Example.COM", PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("bob@example.com"))
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(content().string(not(containsString("passwordHash"))))
                .andExpect(content().string(not(containsString(PASSWORD))));
    }

    @Test
    void passwordsAreStoredAsBcryptHashes() {
        String hash = jdbc.queryForObject(
                "select password_hash from users where email = 'alice@example.com'",
                String.class);

        assertTrue(hash.startsWith("$2"), "expected a BCrypt hash");
        assertNotEquals(PASSWORD, hash);
        assertTrue(encoder.matches(PASSWORD, hash));
    }

    @Test
    void registrationCannotChooseARole() throws Exception {
        mvc.perform(postJson(null, "/api/auth/register", Map.of(
                        "email", "mallory@example.com", "fullName", "Mallory",
                        "password", PASSWORD, "role", "ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.role").value("USER"));

        assertEquals("USER", jdbc.queryForObject(
                "select role from users where email = 'mallory@example.com'", String.class));
    }

    @Test
    void duplicateEmailsAreRefusedIgnoringCase() throws Exception {
        mvc.perform(postJson(null, "/api/auth/register",
                        registration("ALICE@example.com", PASSWORD)))
                .andExpect(status().isConflict());
    }

    @Test
    void registrationValidatesInput() throws Exception {
        mvc.perform(postJson(null, "/api/auth/register",
                        Map.of("email", "not-an-email", "fullName", " ", "password", "short")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        // 73 characters: longer than BCrypt can use
        mvc.perform(postJson(null, "/api/auth/register",
                        registration("long@example.com", "a".repeat(73))))
                .andExpect(status().isBadRequest());

        // 40 characters but 80 bytes: also refused instead of failing with a 500
        mvc.perform(postJson(null, "/api/auth/register",
                        registration("bytes@example.com", "é".repeat(40))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsATokenThatWorks() throws Exception {
        String token = login("ALICE@example.com", PASSWORD);

        mvc.perform(getAs(token, "/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void badLoginsAllGetTheSameAnswer() throws Exception {
        String wrongPassword = mvc.perform(postJson(null, "/api/auth/login",
                        Map.of("email", "alice@example.com", "password", "wrong-password")))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        String unknownEmail = mvc.perform(postJson(null, "/api/auth/login",
                        Map.of("email", "nobody@example.com", "password", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        assertTrue(wrongPassword.contains("Invalid email or password."));
        assertTrue(unknownEmail.contains("Invalid email or password."));

        // overlong password must not crash BCrypt
        mvc.perform(postJson(null, "/api/auth/login",
                        Map.of("email", "alice@example.com", "password", "a".repeat(500))))
                .andExpect(status().isUnauthorized());

        mvc.perform(postJson(null, "/api/auth/login", Map.of("email", "", "password", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void disabledAccountsCannotLogInAndTheirTokensStopWorking() throws Exception {
        mvc.perform(getAs(userToken, "/api/me")).andExpect(status().isOk());

        jdbc.update("update users set enabled = false where email = 'alice@example.com'");

        mvc.perform(getAs(userToken, "/api/me")).andExpect(status().isUnauthorized());
        mvc.perform(postJson(null, "/api/auth/login",
                        Map.of("email", "alice@example.com", "password", PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidTokensAreRejected() throws Exception {
        SecretKey ownKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        SecretKey otherKey = Keys.hmacShaKeyFor(
                "another-secret-another-secret-another-secret".getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();

        String expired = Jwts.builder().issuer("findback").subject("1")
                .issuedAt(Date.from(now.minusSeconds(7200)))
                .expiration(Date.from(now.minusSeconds(3600)))
                .signWith(ownKey).compact();

        String wrongKey = Jwts.builder().issuer("findback").subject("1")
                .expiration(Date.from(now.plusSeconds(3600))).signWith(otherKey).compact();

        String wrongIssuer = Jwts.builder().issuer("someone-else").subject("1")
                .expiration(Date.from(now.plusSeconds(3600))).signWith(ownKey).compact();

        String unsigned = Jwts.builder().issuer("findback").subject("1")
                .expiration(Date.from(now.plusSeconds(3600))).compact();

        String tampered = userToken.substring(0, userToken.length() - 3)
                + (userToken.endsWith("AAA") ? "BBB" : "AAA");

        for (String bad : new String[]{expired, wrongKey, wrongIssuer, unsigned,
                tampered, "garbage", ""}) {
            mvc.perform(getAs(bad, "/api/me"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string("WWW-Authenticate", "Bearer"))
                    .andExpect(jsonPath("$.status").value(401));
        }

        // a token for a user that no longer exists
        String ghost = Jwts.builder().issuer("findback").subject("99999")
                .expiration(Date.from(now.plusSeconds(3600))).signWith(ownKey).compact();
        mvc.perform(getAs(ghost, "/api/me")).andExpect(status().isUnauthorized());
    }
}
