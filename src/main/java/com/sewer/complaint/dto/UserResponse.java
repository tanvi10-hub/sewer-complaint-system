package com.sewer.complaint.dto;

import com.sewer.complaint.entity.Role;
import com.sewer.complaint.entity.User;

// The password hash is left out on purpose.
public record UserResponse(Long id, String name, String email, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
