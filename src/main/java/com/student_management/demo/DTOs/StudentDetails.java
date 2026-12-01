package com.student_management.demo.DTOs;

import com.student_management.demo.entities.Student;
import lombok.Builder;

@Builder
public record StudentDetails(
        Long id,
        String fullName,
        String email
) {

    public static StudentDetails of(Student student)
    {
        if (student == null) return null;

        return StudentDetails.builder()
                .id(student.getId())
                .fullName(student.getFullName())
                .email(student.getEmail())
                .build();
    }
}