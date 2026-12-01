package com.student_management.demo.DTOs;

public record CreateInstructorRequest(
        String fullName,
        String email,
        String bio
) {
};