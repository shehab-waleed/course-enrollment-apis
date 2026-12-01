package com.student_management.demo.controllers;

import com.student_management.demo.DTOs.CreateStudentRequest;
import com.student_management.demo.DTOs.EnrollmentDetails;
import com.student_management.demo.DTOs.StudentDetails;
import com.student_management.demo.exceptions.EmailNotUniqueException;
import com.student_management.demo.exceptions.StudentNotFoundException;
import com.student_management.demo.services.EnrollmentService;
import com.student_management.demo.services.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/students")
public class StudentController {
    @Autowired
    private StudentService studentService;

    @Autowired
    private EnrollmentService enrollmentService;

    @GetMapping
    public ResponseEntity<Page<StudentDetails>> get(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok().body(
                studentService.findAll(page, size)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDetails> getById(@PathVariable Long id)
    {
        StudentDetails StudentDetails = studentService.findById(id);

        if (StudentDetails == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().body(
                StudentDetails
        );
    }

    @PostMapping
    public ResponseEntity<StudentDetails> create(@RequestBody CreateStudentRequest createStudentRequest)
    {
        try {
            StudentDetails studentDetails = studentService.create(createStudentRequest);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    studentDetails
            );
        }catch (EmailNotUniqueException e){
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping("{id}/enrollments")
    public ResponseEntity<List<EnrollmentDetails>> getEnrollments(@PathVariable Long id)
    {
        try {
            return ResponseEntity.ok()
                    .body(
                        enrollmentService.findAllForStudent(id)
                    );
        } catch (StudentNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
