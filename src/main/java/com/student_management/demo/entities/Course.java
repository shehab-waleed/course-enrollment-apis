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
        return status.equals(CourseStatus.PUBLISHED);
    }

    public boolean isArchived() {
        return status.equals(CourseStatus.ARCHIVED);
    }

    public boolean isPublishable() {
        return ! isPublished() && capacity > 0 && price.compareTo(BigDecimal.ZERO) > 0 && ! isArchived();
    }

    public boolean isEditable() {
        return ! isArchived();
    }

    public boolean reachedMaximumCapacity() {
        return capacity <= 0;
    }

    public boolean isEnrollable() {
        return !status.equals(CourseStatus.DRAFT);
    }
}