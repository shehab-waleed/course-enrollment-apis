package com.student_management.demo.DTOs;

import com.student_management.demo.enums.CourseStatus;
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
