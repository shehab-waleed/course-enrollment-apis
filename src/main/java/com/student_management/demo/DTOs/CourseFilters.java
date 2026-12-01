package com.student_management.demo.DTOs;

import com.student_management.demo.enums.CourseStatus;

public record CourseFilters(
        CourseStatus status,
        Long instructorId,
        String keyword
) {
}
