package com.student_management.demo.repositories;

import com.student_management.demo.entities.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstructorRepository extends JpaRepository<Instructor, Long> {
    boolean existsByEmailIgnoreCase(String email);
}
