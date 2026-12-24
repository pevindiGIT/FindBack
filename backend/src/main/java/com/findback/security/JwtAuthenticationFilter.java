package com.findback.security;

import com.findback.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// Not a @Component: it is added to the security chain only (SecurityConfig).
// The user is re-loaded on every request, so a disabled or demoted account
// loses access immediately instead of when its token expires.
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (header != null && header.startsWith("Bearer ")) {

            jwtService.parseUserId(header.substring(7).trim())
                    .flatMap(userRepository::findById)
                    .filter(u -> u.isEnabled())
                    .ifPresent(u -> {
                        AuthUser principal =
                                new AuthUser(u.getId(), u.getEmail(), u.getRole());

                        SecurityContextHolder.getContext().setAuthentication(
                                new UsernamePasswordAuthenticationToken(
                                        principal, null,
                                        List.of(new SimpleGrantedAuthority(
                                                "ROLE_" + u.getRole().name()))));
                    });
        }

        // An invalid token just leaves the request anonymous: protected
        // endpoints then answer 401 through the entry point.
        chain.doFilter(request, response);
    }
}
