package com.student_management.demo.DTOs;

import com.student_management.demo.entities.Instructor;

import java.util.Objects;

public record InstructorDetails(
        Long id,
        String fullName,
        String email,
        String bio
) {
    public static InstructorDetails of(Instructor instructor) {
        Objects.requireNonNull(instructor, "instructor must not be null");

        return new InstructorDetails(
                instructor.getId(),
                instructor.getFullName(),
                instructor.getEmail(),
                instructor.getBio()
        );
    }
}