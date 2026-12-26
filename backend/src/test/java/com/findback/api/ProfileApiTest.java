package com.findback.api;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProfileApiTest extends AbstractApiTest {

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder putProfile(
            String token, Object body) throws Exception {
        return as(token, put("/api/me").contentType("application/json")
                .content(body instanceof String s ? s : json.writeValueAsString(body)));
    }

    private Object password(String current, String next) {
        return Map.of("currentPassword", current, "newPassword", next);
    }

    @Test
    void profileShowsAccountDetailsWithoutAnyPasswordHash() throws Exception {
        mvc.perform(getAs(userToken, "/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.contact").value(nullValue()))
                .andExpect(content().string(not(containsString("assword"))));
    }

    @Test
    void userCanUpdateNameAndContactAndItIsSaved() throws Exception {
        mvc.perform(putProfile(userToken, Map.of("fullName", "  Alice B  ", "contact", " 0771234567 ")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Alice B"))
                .andExpect(jsonPath("$.contact").value("0771234567"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));

        mvc.perform(getAs(userToken, "/api/me"))
                .andExpect(jsonPath("$.fullName").value("Alice B"))
                .andExpect(jsonPath("$.contact").value("0771234567"));

        // blank contact clears it
        mvc.perform(putProfile(userToken, Map.of("fullName", "Alice B", "contact", "   ")))
                .andExpect(jsonPath("$.contact").value(nullValue()));
    }

    @Test
    void roleAndEmailCannotBeChangedThroughTheProfile() throws Exception {
        mvc.perform(putProfile(userToken, "{\"fullName\":\"Alice\",\"role\":\"ADMIN\","
                        + "\"email\":\"evil@example.com\",\"enabled\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));

        mvc.perform(getAs(userToken, "/api/admin/claims")).andExpect(status().isForbidden());
    }

    @Test
    void usersOnlyChangeTheirOwnAccount() throws Exception {
        String bob = register("bob@example.com", "Bob");
        mvc.perform(putProfile(bob, Map.of("fullName", "Bobby")));

        mvc.perform(getAs(userToken, "/api/me")).andExpect(jsonPath("$.fullName").value("Alice"));
        mvc.perform(getAs(bob, "/api/me")).andExpect(jsonPath("$.fullName").value("Bobby"));
    }

    @Test
    void profileValidationReturnsFieldErrors() throws Exception {
        mvc.perform(putProfile(userToken, Map.of("fullName", "   ")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists());

        mvc.perform(putProfile(userToken, Map.of("fullName", "x".repeat(151), "contact", "y".repeat(256))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.contact").exists());

        mvc.perform(getAs(userToken, "/api/me")).andExpect(jsonPath("$.fullName").value("Alice"));
    }

    @Test
    void anonymousCannotReadOrChangeAnAccount() throws Exception {
        mvc.perform(putProfile(null, Map.of("fullName", "X"))).andExpect(status().isUnauthorized());
        mvc.perform(postJson(null, "/api/me/password", password(PASSWORD, "NewPassword#1")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void passwordChangeWorksAndOldPasswordStopsWorking() throws Exception {
        mvc.perform(postJson(userToken, "/api/me/password", password(PASSWORD, "NewPassword#1")))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        // stored as a BCrypt hash, not the plain text
        String hash = jdbc.queryForObject(
                "select password_hash from users where email = 'alice@example.com'", String.class);
        org.junit.jupiter.api.Assertions.assertTrue(hash.startsWith("$2"));
        org.junit.jupiter.api.Assertions.assertTrue(encoder.matches("NewPassword#1", hash));

        mvc.perform(postJson(null, "/api/auth/login",
                        Map.of("email", "alice@example.com", "password", PASSWORD)))
                .andExpect(status().isUnauthorized());
        mvc.perform(postJson(null, "/api/auth/login",
                        Map.of("email", "alice@example.com", "password", "NewPassword#1")))
                .andExpect(status().isOk());
    }

    @Test
    void wrongCurrentPasswordIsRefusedAndNothingChanges() throws Exception {
        mvc.perform(postJson(userToken, "/api/me/password", password("not-my-password", "NewPassword#1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Current password is incorrect."));

        mvc.perform(postJson(null, "/api/auth/login",
                        Map.of("email", "alice@example.com", "password", PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void weakOrUnchangedNewPasswordIsRefused() throws Exception {
        mvc.perform(postJson(userToken, "/api/me/password", password(PASSWORD, "short")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.newPassword").exists());

        mvc.perform(postJson(userToken, "/api/me/password", password(PASSWORD, "x".repeat(73))))
                .andExpect(status().isBadRequest());

        mvc.perform(postJson(userToken, "/api/me/password", password(PASSWORD, PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("different")));

        mvc.perform(postJson(userToken, "/api/me/password", "{\"currentPassword\":\"\",\"newPassword\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.currentPassword").exists());
    }
}
