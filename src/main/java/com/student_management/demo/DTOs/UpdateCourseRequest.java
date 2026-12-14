package com.student_management.demo.DTOs;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateCourseRequest(
        @NotBlank
        @Size(max = 255)
        String title,

        @Size(max = 2000)
        String description,

        @Min(1)
        int capacity,

        @NotNull
        @DecimalMin("0.0")
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,

        @NotNull
        Long instructorId
) {
}
