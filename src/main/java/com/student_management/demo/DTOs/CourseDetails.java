package com.student_management.demo.DTOs;

import com.student_management.demo.entities.Course;
import com.student_management.demo.enums.CourseStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Builder
public record CourseDetails(
        Long id,
        String title,
        String description,
        CourseStatus status,
        BigDecimal price,
        InstructorDetails instructorDetails,
        Long instructorId,
        LocalDateTime createdAt,
        int capacity
) {

    public static CourseDetails of(Course course)
    {
        Objects.requireNonNull(course, "course must not be null");

        return CourseDetails.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .instructorDetails(InstructorDetails.of(course.getInstructor()))
                .instructorId(course.getInstructor().getId())
                .status(course.getStatus())
                .price(course.getPrice())
                .capacity(course.getCapacity())
                .createdAt(course.getCreatedAt())
                .build();
    }
}
