package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.CourseDetails;
import com.student_management.demo.DTOs.CreateInstructorRequest;
import com.student_management.demo.DTOs.InstructorDetails;
import com.student_management.demo.exceptions.EmailOrUsernameIsNotUnique;
import com.student_management.demo.exceptions.InstructorNotExistException;
import com.student_management.demo.services.CourseService;
import com.student_management.demo.services.InstructorService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/instructors")
@RequiredArgsConstructor
public class InstructorController {
    private final InstructorService instructorService;
    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<Page<InstructorDetails>> get(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok().body(
                instructorService.findAll(page, size)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<InstructorDetails> getById(@PathVariable Long id)
    {
        InstructorDetails instructorDetails = instructorService.findById(id);

        if (instructorDetails == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().body(
                instructorDetails
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InstructorDetails> create(@RequestBody CreateInstructorRequest createInstructorRequest)
    {
        try {
            InstructorDetails instructorDetails = instructorService.create(createInstructorRequest);

            return ResponseEntity.created(URI.create("/api/instructors/" + instructorDetails.id()))
                    .body(instructorDetails);
        }catch (EmailOrUsernameIsNotUnique e){
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping("/{id}/courses")
    public ResponseEntity<List<CourseDetails>> getCourses(@PathVariable Long id)
    {
        try {
            return ResponseEntity.ok().body(
                courseService.findForInstructor(id)
            );
        }catch (InstructorNotExistException e){
            return ResponseEntity.notFound().build();
        }
    }
}
