package com.findback.service;

import com.findback.entity.Role;
import com.findback.entity.User;
import com.findback.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Creates the first admin from environment variables at startup:
 * FINDBACK_ADMIN_EMAIL, FINDBACK_ADMIN_PASSWORD (min 12 chars) and
 * optionally FINDBACK_ADMIN_NAME. Nothing is seeded when they are not set.
 * An existing account is never changed, so restarts do not reset a password
 * and a normal user is never silently promoted. The password is never logged.
 */
@Component
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);
    static final int MIN_PASSWORD_LENGTH = 12;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String fullName;

    public AdminSeeder(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${findback.admin.email:}") String email,
            @Value("${findback.admin.password:}") String password,
            @Value("${findback.admin.full-name:Administrator}") String fullName) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
        this.fullName = fullName.isBlank() ? "Administrator" : fullName.trim();
    }

    @Override
    public void run(ApplicationArguments args) {

        if (email.isEmpty() && password.isEmpty()) {
            log.info("No admin seeding configured (FINDBACK_ADMIN_EMAIL / "
                    + "FINDBACK_ADMIN_PASSWORD not set).");
            return;
        }

        // Half-configured or weak settings stop the startup on purpose.
        if (email.isEmpty() || !email.contains("@")) {
            throw new IllegalStateException(
                    "FINDBACK_ADMIN_EMAIL must be a valid email address.");
        }

        if (password.length() < MIN_PASSWORD_LENGTH
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "FINDBACK_ADMIN_PASSWORD must be " + MIN_PASSWORD_LENGTH
                            + " to 72 characters.");
        }

        User existing = userRepository.findByEmail(email).orElse(null);

        if (existing == null) {
            userRepository.save(new User(email, fullName,
                    passwordEncoder.encode(password), Role.ADMIN));
            log.info("Admin account created for {}.", email);

        } else if (existing.getRole() != Role.ADMIN) {
            log.warn("{} already exists as a normal user and was NOT promoted.",
                    email);
        } else {
            log.info("Admin account {} already exists; left unchanged.", email);
        }
    }
}
