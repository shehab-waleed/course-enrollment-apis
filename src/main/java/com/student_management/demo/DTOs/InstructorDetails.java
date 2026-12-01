package com.student_management.demo.DTOs;

import com.student_management.demo.entities.Instructor;

public record InstructorDetails(
        Long id,
        String fullName,
        String email,
        String bio
) {
    public static InstructorDetails of(Instructor instructor) {
        if  (instructor == null) {
            return null;
        }

        return new InstructorDetails(
                instructor.getId(),
                instructor.getFullName(),
                instructor.getEmail(),
                instructor.getBio()
        );
    }
}