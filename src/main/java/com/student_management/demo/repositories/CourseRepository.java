package com.student_management.demo.repositories;

import com.student_management.demo.entities.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {
    Page<Course> findAllByStatus(String status, Pageable pageable);
    List<Course> findByInstructorId(Long id);
    boolean existsByTitleAndInstructorId(String title, Long instructorId);
}
