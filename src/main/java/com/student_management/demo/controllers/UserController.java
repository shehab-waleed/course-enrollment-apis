package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.EnrollmentDetails;
import com.student_management.demo.DTOs.UserDetails;
import com.student_management.demo.exceptions.UserNotFoundException;
import com.student_management.demo.services.EnrollmentService;
import com.student_management.demo.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final EnrollmentService enrollmentService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserDetails>> get(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok().body(
                userService.findAll(page, size)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.user.id")
    public ResponseEntity<UserDetails> getById(@PathVariable Long id)
    {
        UserDetails userDetails = userService.findById(id);

        if (userDetails == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().body(
                userDetails
        );
    }

    @GetMapping("/{id}/enrollments")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.user.id")
    public ResponseEntity<List<EnrollmentDetails>> getEnrollments(@PathVariable Long id)
    {
        try {
            return ResponseEntity.ok()
                    .body(
                        enrollmentService.findAllForUser(id)
                    );
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
