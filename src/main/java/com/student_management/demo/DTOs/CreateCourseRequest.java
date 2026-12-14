package com.student_management.demo.DTOs;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CreateCourseRequest(
    String title,
    String description,
    BigDecimal price,
    int capacity,
    Long instructorId
) {
}
