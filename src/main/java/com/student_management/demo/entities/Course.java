package com.student_management.demo.entities;

import com.student_management.demo.enums.CourseStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(indexes = {
        @Index(name = "idx_courses_instructor_title", columnList = "instructor_id, title"),
        @Index(name = "idx_courses_status", columnList = "status")
})
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int capacity;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private CourseStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    @Version
    private Long version;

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