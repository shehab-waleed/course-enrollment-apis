package com.student_management.demo.services;

import com.student_management.demo.DTOs.CreateInstructorRequest;
import com.student_management.demo.DTOs.CreateStudentRequest;
import com.student_management.demo.DTOs.InstructorDetails;
import com.student_management.demo.DTOs.StudentDetails;
import com.student_management.demo.entities.Instructor;
import com.student_management.demo.entities.Student;
import com.student_management.demo.exceptions.EmailNotUniqueException;
import com.student_management.demo.repositories.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class StudentService {
    @Autowired
    private StudentRepository studentRepository;

    public Page<StudentDetails> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<StudentDetails> studnets = studentRepository.findAll(pageable)
                .map(StudentDetails::of);

        return studnets;
    }

    public StudentDetails findById(Long id) {
        Student student = studentRepository.findById(id).orElse(null);

        return StudentDetails.of(student);
    }

    public StudentDetails create(CreateStudentRequest createStudentRequest) throws EmailNotUniqueException {

        if (studentRepository.existsByEmailIgnoreCase(createStudentRequest.email()))
        {
            throw new EmailNotUniqueException();
        }

        Student student = Student.builder()
                .fullName(createStudentRequest.fullName())
                .email(createStudentRequest.email())
                .createdAt(LocalDateTime.now())
                .build();

        studentRepository.save(student);

        return StudentDetails.of(student);
    }
}
