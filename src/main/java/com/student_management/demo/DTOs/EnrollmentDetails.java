package com.student_management.demo.DTOs;

import com.student_management.demo.entities.Enrollment;
import com.student_management.demo.enums.EnrollmentStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Objects;

@Builder
public record EnrollmentDetails(
        Long id,
        LocalDateTime enrolledAt,
        LocalDateTime cancelledAt,
        EnrollmentStatus status,
        Long userId,
        Long courseId
) {
    public static EnrollmentDetails of(Enrollment enrollment) {
        Objects.requireNonNull(enrollment, "enrollment must not be null");
        Objects.requireNonNull(enrollment.getUser(), "enrollment user must not be null");
        Objects.requireNonNull(enrollment.getCourse(), "enrollment course must not be null");

        return EnrollmentDetails.builder()
                .id(enrollment.getId())
                .enrolledAt(enrollment.getEnrolledAt())
                .cancelledAt(enrollment.getCancelledAt())
                .status(enrollment.getStatus())
                .userId(enrollment.getUser().getId())
                .courseId(enrollment.getCourse().getId())
                .build();
    }
}