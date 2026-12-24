package com.findback.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Phase 1 skeleton: stateless API, BCrypt encoder, only health is public.
// The JWT filter and per-endpoint rules are added in the auth phase.
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Value("${findback.open-admin:false}") boolean openAdmin)
            throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s ->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/actuator/health").permitAll();

                    // TEMPORARY until the auth phase: admin endpoints (claim
                    // review, claimant contact details) are closed unless
                    // findback.open-admin=true is set for local development.
                    // Then replace this with hasRole("ADMIN").
                    if (openAdmin) {
                        auth.requestMatchers("/api/admin/**").permitAll();
                    } else {
                        auth.requestMatchers("/api/admin/**").denyAll();
                    }

                    auth.requestMatchers("/api/**").permitAll();
                    auth.anyRequest().authenticated();
                });

        return http.build();
    }
}
