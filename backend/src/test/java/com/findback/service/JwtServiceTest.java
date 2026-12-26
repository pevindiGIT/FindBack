package com.findback.service;

import com.findback.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String DEV = "dev-only-secret-change-me-dev-only-secret-change-me";
    private static final String REAL = "a-long-random-production-secret-1234567890";

    private MockEnvironment env(String... profiles) {
        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles(profiles);
        return env;
    }

    @Test
    void productionRefusesTheDevelopmentSecret() {
        assertThrows(IllegalStateException.class, () -> new JwtService(DEV, 120, env("prod")));
        assertDoesNotThrow(() -> new JwtService(REAL, 120, env("prod")));
    }

    @Test
    void developmentStillAllowsTheDefaultSecret() {
        assertDoesNotThrow(() -> new JwtService(DEV, 120, env()));
    }

    @Test
    void shortSecretsAreRefusedEverywhere() {
        assertThrows(IllegalStateException.class, () -> new JwtService("short", 120, env()));
    }
}
