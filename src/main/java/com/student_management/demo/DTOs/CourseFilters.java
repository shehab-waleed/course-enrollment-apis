package com.student_management.demo.DTOs;

import com.student_management.demo.enums.CourseStatus;
import jakarta.validation.constraints.Size;

public record CourseFilters(
        CourseStatus status,
        Long instructorId,

        @Size(max = 255)
        String keyword
) {
}
