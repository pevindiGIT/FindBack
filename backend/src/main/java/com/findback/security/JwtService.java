package com.findback.security;

import com.findback.entity.User;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Component
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final String ISSUER = "findback";

    private final SecretKey key;
    private final Duration lifetime;

    public JwtService(@Value("${findback.jwt.secret}") String secret,
                      @Value("${findback.jwt.expiration-minutes}") long minutes,
                      Environment environment) {

        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);

        if (bytes.length < 32) {
            throw new IllegalStateException(
                    "findback.jwt.secret (JWT_SECRET) must be at least 32 bytes.");
        }

        boolean devSecret = secret.startsWith("dev-only-secret");

        // Fail fast: a production server must never sign tokens with the
        // public development secret (it is in the source code).
        if (devSecret && environment.acceptsProfiles(Profiles.of("prod"))) {
            throw new IllegalStateException(
                    "JWT_SECRET is the development default. Set a long random JWT_SECRET.");
        }

        if (devSecret) {
            log.warn("Using the development JWT secret. "
                    + "Set JWT_SECRET to a long random value outside local development.");
        }

        this.key = Keys.hmacShaKeyFor(bytes);
        this.lifetime = Duration.ofMinutes(minutes);
    }

    public String createToken(User user) {

        Instant now = Instant.now();

        return Jwts.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(user.getId()))
                .claim("role", user.getRole().name())   // informational only
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(key)
                .compact();
    }

    public long expiresInSeconds() {
        return lifetime.toSeconds();
    }

    // The user id inside a valid, unexpired token signed by this server.
    // Anything else (bad signature, expired, unsigned, garbage) gives empty.
    public Optional<Long> parseUserId(String token) {
        try {
            String subject = Jwts.parser().verifyWith(key).requireIssuer(ISSUER)
                    .build().parseSignedClaims(token).getPayload().getSubject();

            return Optional.of(Long.parseLong(subject));

        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
