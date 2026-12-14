package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.EnrollmentDetails;
import com.student_management.demo.entities.UserPrincipal;
import com.student_management.demo.exceptions.*;
import com.student_management.demo.services.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @PostMapping("/courses/{courseId}/enrollments")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentDetails> enroll(
            @PathVariable Long courseId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        try {
            EnrollmentDetails enrollmentDetails = enrollmentService.enroll(courseId, principal.getUser().getId());

            return ResponseEntity.created(URI.create("/api/enrollments/" + enrollmentDetails.id()))
                    .body(enrollmentDetails);
        }catch(UserNotFoundException | CourseNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
        catch (CourseCapacityReachedException | CourseCannotBeEnrolled ex)
        {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @DeleteMapping("/enrollments/{id}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<EnrollmentDetails> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        try{
            return ResponseEntity.ok()
                    .body(
                        enrollmentService.cancel(
                                id,
                                principal.getUser().getId(),
                                principal.getUser().getRole()
                        )
                    );
        }catch (EnrollmentNotFoundException ex)
        {
            return ResponseEntity.notFound().build();
        }
    }
}
