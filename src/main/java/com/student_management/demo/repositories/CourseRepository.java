package com.student_management.demo.repositories;

import com.student_management.demo.entities.Course;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {
    @EntityGraph(attributePaths = {"instructor"})
    List<Course> findByInstructorId(Long id);

    boolean existsByTitleAndInstructorId(String title, Long instructorId);

    @Override
    @EntityGraph(attributePaths = {"instructor"})
    Page<Course> findAll(Specification<Course> specification, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"instructor"})
    Optional<Course> findById(Long id);

    @EntityGraph(attributePaths = {"instructor"})
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select course from Course course where course.id = :id")
    Optional<Course> findByIdForUpdate(@Param("id") Long id);
}
