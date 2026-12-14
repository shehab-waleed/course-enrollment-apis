package com.student_management.demo.DTOs;

import com.student_management.demo.entities.User;
import com.student_management.demo.enums.Role;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserDetails(
        Long id,
        String fullName,
        String email,
        String username,
        Role role,
        LocalDateTime createdAt
) {

    public static UserDetails of(User user)
    {
        if (user == null) return null;

        return UserDetails.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .username(user.getUsername())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
