package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.EnrollmentDetails;
import com.student_management.demo.aspects.LogRequestDuration;
import com.student_management.demo.entities.UserPrincipal;
import com.student_management.demo.services.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@LogRequestDuration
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
        EnrollmentDetails enrollmentDetails = enrollmentService.enroll(courseId, principal.getUser().getId());

        return ResponseEntity.created(URI.create("/api/enrollments/" + enrollmentDetails.id()))
                .body(enrollmentDetails);
    }

    @DeleteMapping("/enrollments/{id}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<EnrollmentDetails> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok()
                .body(
                        enrollmentService.cancel(
                                id,
                                principal.getUser().getId(),
                                principal.getUser().getRole()
                        )
                );
    }
}
