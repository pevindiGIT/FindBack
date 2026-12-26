package com.findback.dto;

import com.findback.entity.Role;
import com.findback.entity.User;

import java.time.Instant;

// Never carries the password hash. `contact` is null until the user sets it.
public record UserResponse(Long id, String email, String fullName, Role role,
                           String contact, Instant createdAt) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getFullName(),
                u.getRole(), u.getContact(), u.getCreatedAt());
    }
}
