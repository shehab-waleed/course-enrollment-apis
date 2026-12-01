package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.CreateEnrollmentRequest;
import com.student_management.demo.DTOs.EnrollmentDetails;
import com.student_management.demo.exceptions.*;
import com.student_management.demo.services.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class EnrollmentController {
    @Autowired
    private EnrollmentService enrollmentService;

    @PostMapping("/courses/{courseId}/enrollments")
    public ResponseEntity<EnrollmentDetails> enroll(
            @PathVariable Long courseId,
            @RequestBody CreateEnrollmentRequest createEnrollmentRequest
    ) throws CourseCapacityReachedException, CourseNotFoundException, StudentNotFoundException {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    enrollmentService.enroll(courseId, createEnrollmentRequest)
            );
        }catch(StudentNotFoundException | CourseNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
        catch (CourseCapacityReachedException | CourseCannotBeEnrolled ex)
        {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        }
    }

    @DeleteMapping("/enrollments/{id}")
    public ResponseEntity<EnrollmentDetails> delete(@PathVariable Long id)
    {
        try{
            return ResponseEntity.ok()
                    .body(
                        enrollmentService.cancel(id)
                    );
        }catch (EnrollmentNotFoundException ex)
        {
            return ResponseEntity.notFound().build();
        }
    }
}
