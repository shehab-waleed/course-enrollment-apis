package com.student_management.demo.persistence;

import com.student_management.demo.entities.Course;
import com.student_management.demo.entities.Enrollment;
import com.student_management.demo.entities.Instructor;
import com.student_management.demo.enums.CourseStatus;
import com.student_management.demo.enums.EnrollmentStatus;
import com.student_management.demo.support.ApiIntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DatabaseConstraintsIntegrationTest extends ApiIntegrationTestSupport {

    @Test
    void courseRequiresInstructorAndValidColumnLengths() {
        Instructor instructor = createInstructor();
        Course course = createCourse(instructor, CourseStatus.DRAFT, 2);

        assertThatThrownBy(() -> courseRepository.saveAndFlush(Course.builder()
                .title("No instructor")
                .price(course.getPrice())
                .capacity(2)
                .status(CourseStatus.DRAFT)
                .createdAt(LocalDateTime.now())
                .build()))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> courseRepository.saveAndFlush(Course.builder()
                .title(course.getTitle())
                .description("x".repeat(2001))
                .price(course.getPrice())
                .capacity(2)
                .status(CourseStatus.DRAFT)
                .createdAt(LocalDateTime.now())
                .instructor(instructor)
                .build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enrollmentRequiresUserAndCourse() {
        assertThatThrownBy(() -> enrollmentRepository.saveAndFlush(Enrollment.builder()
                .enrolledAt(LocalDateTime.now())
                .status(EnrollmentStatus.ACTIVE)
                .course(createCourse(createInstructor(), CourseStatus.PUBLISHED, 2))
                .build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void staleEntityUpdateFailsWithOptimisticLockingException() {
        Course course = createCourse(createInstructor(), CourseStatus.DRAFT, 2);
        Course firstCopy = courseRepository.findById(course.getId()).orElseThrow();
        Course staleCopy = courseRepository.findById(course.getId()).orElseThrow();

        firstCopy.setTitle("First update");
        courseRepository.saveAndFlush(firstCopy);

        staleCopy.setTitle("Stale update");

        assertThatThrownBy(() -> courseRepository.saveAndFlush(staleCopy))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }
}
