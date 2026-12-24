package com.findback.dto;

import com.findback.entity.Role;
import com.findback.entity.User;

public record UserResponse(Long id, String email, String fullName, Role role) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.getRole());
    }
}
