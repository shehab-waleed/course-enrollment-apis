package com.student_management.demo.DTOs;

import lombok.Builder;

@Builder
public record CreateEnrollmentRequest(
        Long studentId
) {
}
