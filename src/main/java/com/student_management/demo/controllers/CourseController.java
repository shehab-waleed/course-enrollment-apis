package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.*;
import com.student_management.demo.enums.EnrollmentStatus;
import com.student_management.demo.exceptions.*;
import com.student_management.demo.exceptions.CourseAlreadyExistsException;
import com.student_management.demo.services.CourseService;
import com.student_management.demo.services.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    @GetMapping
    public ResponseEntity<Page<CourseDetails>> findAll(
            @ModelAttribute CourseFilters courseFilters,
            Pageable pageable
            ) {
        return ResponseEntity.ok().body(courseService.findAll(
                pageable,
                courseFilters
        ));
    }

    @GetMapping("{id}")
    public ResponseEntity<CourseDetails> findById(@PathVariable Long id) {
        CourseDetails courseDetails = courseService.findById(id);

        if (courseDetails == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().body(courseDetails);
    }

    @PostMapping
    public ResponseEntity<CourseDetails> create(@RequestBody CreateCourseRequest createCourseRequest)
    {
        try{
            return ResponseEntity.status(HttpStatus.CREATED).body(
                courseService.create(
                        createCourseRequest
                )
            );
        }catch (InstructorNotExistException | CourseAlreadyExistsException ex)
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PutMapping({"{id}"})
    public ResponseEntity<CourseDetails> update(@PathVariable int id, @RequestBody UpdateCourseRequest updateCourseRequest) {
        try{
            return ResponseEntity.ok().body(
                    courseService.update(id, updateCourseRequest)
            );
        }catch (CourseNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }catch(CourseCannotBeEditied ex)
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PatchMapping("{id}/publish")
    public ResponseEntity<CourseDetails> publish(@PathVariable int id) {
        try{
            return ResponseEntity.ok().body(
                    courseService.publish(id)
            );
        }catch (CourseCannotBePublished ex) {
            return ResponseEntity.badRequest().build();
        }catch (CourseNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("{id}/archive")
    public ResponseEntity<CourseDetails> archive(@PathVariable int id) {
        try{
            return ResponseEntity.ok().body(
                    courseService.archive(id)
            );
        }catch (CourseCannotBeArchievedException ex) {
            return ResponseEntity.badRequest().build();
        }catch (CourseNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("{id}/enrollments")
    public ResponseEntity<List<EnrollmentDetails>> findEnrollments(@PathVariable Long id) {
        try {
            return ResponseEntity.ok().body(
                    enrollmentService.findAllForCourse(id)
            );
        } catch (CourseNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
