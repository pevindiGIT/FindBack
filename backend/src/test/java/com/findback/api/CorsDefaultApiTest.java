package com.findback.api;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// With CORS_ALLOWED_ORIGINS unset no browser origin is trusted.
class CorsDefaultApiTest extends AbstractApiTest {

    @Test
    void noOriginIsAllowedByDefault() throws Exception {
        mvc.perform(options("/api/items").header("Origin", "https://any.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
