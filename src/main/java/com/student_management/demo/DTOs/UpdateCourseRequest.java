package com.student_management.demo.DTOs;

import java.math.BigDecimal;

public record UpdateCourseRequest(
        String title,
        String description,
        int capacity,
        BigDecimal price,
        Long instructorId
) {
}
