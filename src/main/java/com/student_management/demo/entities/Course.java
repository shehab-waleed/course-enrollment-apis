package com.student_management.demo.entities;

import com.student_management.demo.enums.CourseStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private int capacity;

    @Enumerated(EnumType.STRING)
    private CourseStatus status;
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private Instructor instructor;

    public boolean isPublished() {
        return status == CourseStatus.PUBLISHED;
    }

    public boolean isArchived() {
        return status == CourseStatus.ARCHIVED;
    }

    public boolean isPublishable() {
        return ! isPublished()
                && ! isArchived()
                && title != null
                && ! title.isBlank()
                && price != null
                && price.compareTo(BigDecimal.ZERO) >= 0
                && capacity > 0;
    }

    public boolean isEditable() {
        return status != CourseStatus.ARCHIVED;
    }

    public boolean isEnrollable() {
        return status == CourseStatus.PUBLISHED;
    }
}