package com.student_management.demo.DTOs;

import com.student_management.demo.entities.User;
import lombok.Builder;

@Builder
public record UserDetails(
        Long id,
        String fullName,
        String email,
        String username
) {

    public static UserDetails of(User user)
    {
        if (user == null) return null;

        return UserDetails.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .username(user.getUsername())
                .build();
    }
}
