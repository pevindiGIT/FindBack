package com.findback.api;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Cross-cutting security checks: private data, error bodies, CORS.
class HardeningApiTest extends AbstractApiTest {

    private static final String TODAY = LocalDate.now().toString();

    @Test
    void matchEndpointsNeverContainContactDetails() throws Exception {
        createItem(userToken, "LOST", "Phone", "Electronics", "Library", TODAY);
        String found = createItem(userToken, "FOUND", "Phone", "Electronics", "Library", TODAY);

        for (String url : new String[]{"/api/matches", "/api/items/" + found + "/matches",
                "/api/items/FB001/matches"}) {
            mvc.perform(get(url))
                    .andExpect(status().isOk())
                    .andExpect(content().string(not(containsString("secret@mail.com"))))
                    .andExpect(content().string(not(containsString("contact"))));
        }
    }

    @Test
    void errorResponsesDoNotLeakInternals() throws Exception {
        var responses = new org.springframework.test.web.servlet.ResultActions[]{
                mvc.perform(get("/api/does-not-exist")),
                mvc.perform(get("/api/items/not-a-code")),
                mvc.perform(delete("/api/items/FB001")),
                mvc.perform(postJson(userToken, "/api/items", "{not json")),
                mvc.perform(postJson(userToken, "/api/items", "{\"type\":\"BOGUS\"}")),
                mvc.perform(post("/api/auth/login").contentType("text/plain").content("x")),
                mvc.perform(getAs(userToken, "/api/admin/claims")),
                mvc.perform(get("/api/me"))};

        for (var response : responses) {
            response.andExpect(content().string(not(anyOf(
                    containsString("Exception"), containsString("at com."),
                    containsString("at org."), containsString("stackTrace"),
                    containsString("jdbc"), containsString("password_hash"),
                    containsString("SELECT"), containsString("select ")))));
        }
    }

    @Test
    void malformedAuthorizationHeadersAreAnonymous() throws Exception {
        for (String header : new String[]{"Bearer", "Bearer ", "Basic abc", "bearer " + userToken,
                userToken}) {
            mvc.perform(get("/api/me").header("Authorization", header))
                    .andExpect(status().isUnauthorized());
        }
    }

    @Test
    void userCannotReachAnotherUsersItemsOrClaimsThroughPublicOrOwnEndpoints() throws Exception {
        String bob = register("bob@example.com", "Bob");
        String found = createItem(userToken, "FOUND", "Phone", "Electronics", "Library", TODAY);
        mvc.perform(postJson(bob, "/api/claims", claim(found))).andExpect(status().isCreated());

        // the reporter (alice) did not make the claim, so she cannot read it
        mvc.perform(getAs(userToken, "/api/me/claims/CL001")).andExpect(status().isNotFound());
        // bob's own list never includes alice's private contact
        mvc.perform(getAs(bob, "/api/me/items")).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(getAs(bob, "/api/items/" + found))
                .andExpect(content().string(not(containsString("secret@mail.com"))));
    }

    @Test
    void thereIsNoWayToWriteAUsersRoleOrPasswordHashThroughTheApi() throws Exception {
        mvc.perform(as(userToken, put("/api/me").contentType("application/json")
                        .content(json.writeValueAsString(Map.of("fullName", "Alice",
                                "role", "ADMIN", "passwordHash", "x", "id", 1)))))
                .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertEquals("USER", jdbc.queryForObject(
                "select role from users where email = 'alice@example.com'", String.class));
        mvc.perform(postJson(null, "/api/auth/login",
                        Map.of("email", "alice@example.com", "password", PASSWORD)))
                .andExpect(status().isOk());
    }
}
