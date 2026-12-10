package com.student_management.demo.DTOs;

public record RegisterUserRequest(
        String username,
        String password,
        String fullName,
        String email
) {
}
