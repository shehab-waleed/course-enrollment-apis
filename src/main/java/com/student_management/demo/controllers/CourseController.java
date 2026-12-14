package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.*;
import com.student_management.demo.services.CourseService;
import com.student_management.demo.services.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    @GetMapping
    public ResponseEntity<Page<CourseDetails>> findAll(
            @Valid @ModelAttribute CourseFilters courseFilters,
            Pageable pageable
            ) {
        return ResponseEntity.ok().body(courseService.findAll(
                pageable,
                courseFilters
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDetails> findById(@PathVariable Long id) {
        CourseDetails courseDetails = courseService.findById(id);

        if (courseDetails == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().body(courseDetails);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseDetails> create(@Valid @RequestBody CreateCourseRequest createCourseRequest)
    {
        CourseDetails courseDetails = courseService.create(createCourseRequest);

        return ResponseEntity.created(URI.create("/api/courses/" + courseDetails.id()))
                .body(courseDetails);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseDetails> update(@PathVariable Long id, @Valid @RequestBody UpdateCourseRequest updateCourseRequest) {
        return ResponseEntity.ok().body(
                courseService.update(id, updateCourseRequest)
        );
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseDetails> publish(@PathVariable Long id) {
        return ResponseEntity.ok().body(
                courseService.publish(id)
        );
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseDetails> archive(@PathVariable Long id) {
        return ResponseEntity.ok().body(
                courseService.archive(id)
        );
    }

    @GetMapping("/{id}/enrollments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EnrollmentDetails>> findEnrollments(@PathVariable Long id) {
        return ResponseEntity.ok().body(
                enrollmentService.findAllForCourse(id)
        );
    }
}
