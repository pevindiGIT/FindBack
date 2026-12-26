package com.findback.api;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestPropertySource(properties =
        "findback.cors.allowed-origins=https://findback.example.edu, https://www.example.edu")
class CorsApiTest extends AbstractApiTest {

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder preflight(String origin) {
        return options("/api/items").header("Origin", origin)
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "authorization");
    }

    @Test
    void onlyConfiguredOriginsAreAllowed() throws Exception {
        mvc.perform(preflight("https://findback.example.edu"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://findback.example.edu"));

        mvc.perform(preflight("https://www.example.edu"))
                .andExpect(header().string("Access-Control-Allow-Origin", "https://www.example.edu"));

        mvc.perform(preflight("https://evil.example.com")).andExpect(status().isForbidden());
    }
}
