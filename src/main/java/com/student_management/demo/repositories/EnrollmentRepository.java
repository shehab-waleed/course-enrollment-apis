package com.student_management.demo.repositories;

import com.student_management.demo.entities.Enrollment;
import com.student_management.demo.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findAllByUserIdAndStatus(Long id, EnrollmentStatus enrollmentStatus);

    List<Enrollment> findAllByCourseId(Long id);

    boolean existsByUserIdAndCourseIdAndStatus(Long userId, Long courseId, EnrollmentStatus enrollmentStatus);

    boolean existsByCourseIdAndStatus(Long courseId, EnrollmentStatus enrollmentStatus);

    int countByCourseIdAndStatus(Long courseId, EnrollmentStatus enrollmentStatus);
}
