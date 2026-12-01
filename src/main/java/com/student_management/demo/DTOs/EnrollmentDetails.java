package com.student_management.demo.DTOs;

import com.student_management.demo.entities.Enrollment;
import com.student_management.demo.enums.EnrollmentStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record EnrollmentDetails(
        Long id,
        LocalDateTime enrolledAt,
        EnrollmentStatus status
) {
    public static EnrollmentDetails of(Enrollment enrollment) {
        return EnrollmentDetails.builder()
                .id(enrollment.getId())
                .enrolledAt(enrollment.getEnrolledAt())
                .status(enrollment.getStatus())
                .build();
    }
}