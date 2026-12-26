package com.findback.config;

import com.findback.repository.UserRepository;
import com.findback.security.JsonErrorWriter;
import com.findback.security.JwtAuthenticationFilter;
import com.findback.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Stateless JWT security. Rules are checked top to bottom.
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Browser origins allowed to call the API (CORS_ALLOWED_ORIGINS, comma
    // separated). Empty = none: right when the frontend is served from the same
    // origin as the API (reverse proxy) or through the Vite dev proxy.
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${findback.cors.allowed-origins:}") List<String> origins) {

        List<String> allowed = origins.stream()
                .map(String::trim).filter(o -> !o.isEmpty()).toList();

        if (allowed.contains("*")) {
            throw new IllegalStateException(
                    "CORS_ALLOWED_ORIGINS must list exact origins, not *.");
        }

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        if (!allowed.isEmpty()) {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedOrigins(allowed);
            config.setAllowedMethods(List.of("GET", "POST", "PUT", "OPTIONS"));
            config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
            config.setAllowCredentials(false);   // bearer token, no cookies
            config.setMaxAge(3600L);
            source.registerCorsConfiguration("/api/**", config);
        }
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            JwtService jwtService, UserRepository userRepository,
            JsonErrorWriter errors) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)   // bearer tokens, no cookies
                .cors(Customizer.withDefaults())
                .sessionManagement(s ->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) ->
                                errors.write(res, HttpStatus.UNAUTHORIZED,
                                        "Authentication required."))
                        .accessDeniedHandler((req, res, ex) ->
                                errors.write(res, HttpStatus.FORBIDDEN,
                                        "You do not have permission to do this.")))
                .addFilterBefore(
                        new JwtAuthenticationFilter(jwtService, userRepository),
                        UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        // public browsing (contact details are never in these)
                        .requestMatchers(HttpMethod.GET,
                                "/api/items", "/api/items/**", "/api/matches")
                                .permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // everything else under /api needs a logged-in user
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll());

        return http.build();
    }
}
