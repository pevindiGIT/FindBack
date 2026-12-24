package com.findback.security;

import com.findback.entity.Role;

// The logged-in user, as seen by controllers (@AuthenticationPrincipal).
public record AuthUser(Long id, String email, Role role) {
}
