package com.student_management.demo.DTOs;


public record CreateStudentRequest(
        String fullName,
        String email
) {
}