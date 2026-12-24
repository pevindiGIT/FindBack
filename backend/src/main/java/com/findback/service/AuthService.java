package com.findback.service;

import com.findback.dto.AuthResponse;
import com.findback.dto.LoginRequest;
import com.findback.dto.RegisterRequest;
import com.findback.dto.UserResponse;
import com.findback.entity.Role;
import com.findback.entity.User;
import com.findback.exception.BadRequestException;
import com.findback.exception.ConflictException;
import com.findback.exception.UnauthorizedException;
import com.findback.repository.UserRepository;
import com.findback.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private static final String BAD_LOGIN = "Invalid email or password.";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Compared against when the email is unknown, so a login attempt takes
    // about the same time whether or not the account exists.
    private final String dummyHash;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    // Public registration always creates a USER; admins are seeded (AdminSeeder).
    @Transactional
    public AuthResponse register(RegisterRequest req) {

        String email = normaliseEmail(req.email());

        if (tooLongForBcrypt(req.password())) {
            throw new BadRequestException("password must be at most 72 bytes.");
        }

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(
                    "An account with this email already exists.");
        }

        User user = userRepository.saveAndFlush(new User(email,
                req.fullName().trim(), passwordEncoder.encode(req.password()),
                Role.USER));

        return response(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {

        User user = userRepository.findByEmail(normaliseEmail(req.email()))
                .orElse(null);

        boolean passwordOk = !tooLongForBcrypt(req.password())
                && passwordEncoder.matches(req.password(),
                        user != null ? user.getPasswordHash() : dummyHash);

        // Same answer for unknown email, wrong password and disabled account.
        if (user == null || !passwordOk || !user.isEnabled()) {
            throw new UnauthorizedException(BAD_LOGIN);
        }

        return response(user);
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return userRepository.findById(userId).map(UserResponse::from)
                .orElseThrow(() -> new UnauthorizedException("Authentication required."));
    }

    private AuthResponse response(User user) {
        return new AuthResponse(jwtService.createToken(user), "Bearer",
                jwtService.expiresInSeconds(), UserResponse.from(user));
    }

    private static String normaliseEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean tooLongForBcrypt(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > 72;
    }
}
