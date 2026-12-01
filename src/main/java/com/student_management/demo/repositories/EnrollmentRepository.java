package com.student_management.demo.repositories;

import com.student_management.demo.entities.Enrollment;
import com.student_management.demo.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findAllByStudentIdAndStatus(Long id, EnrollmentStatus enrollmentStatus);

    List<Enrollment> findAllByCourseIdAndStatus(Long id, EnrollmentStatus enrollmentStatus);

    boolean existsByStudentIdAndCourseIdAndStatus(Long studentId, Long courseId, EnrollmentStatus enrollmentStatus);

    boolean existsByCourseIdAndStatus(Long courseId, EnrollmentStatus enrollmentStatus);

    int countByCourseIdAndStatus(Long courseId, EnrollmentStatus enrollmentStatus);
}
