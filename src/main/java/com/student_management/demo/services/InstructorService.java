package com.student_management.demo.services;

import com.student_management.demo.DTOs.CreateInstructorRequest;
import com.student_management.demo.DTOs.InstructorDetails;
import com.student_management.demo.entities.Instructor;
import com.student_management.demo.exceptions.EmailNotUniqueException;
import com.student_management.demo.repositories.InstructorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstructorService {
    @Autowired
    private InstructorRepository instructorRepository;


    public Page<InstructorDetails> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<InstructorDetails> instructors = instructorRepository.findAll(pageable)
                .map(InstructorDetails::of);

        return instructors;
    }

    public InstructorDetails findById(Long id) {
        Instructor instructor = instructorRepository.findById(id).orElse(null);

        return InstructorDetails.of(instructor);
    }

    public InstructorDetails create(CreateInstructorRequest createInstructorRequest) throws EmailNotUniqueException {

        if (instructorRepository.existsByEmailIgnoreCase(createInstructorRequest.email()))
        {
            throw new EmailNotUniqueException();
        }

        Instructor instructor = Instructor.builder()
                .fullName(createInstructorRequest.fullName())
                .email(createInstructorRequest.email())
                .bio(createInstructorRequest.bio())
                .build();

        instructorRepository.save(instructor);

        return InstructorDetails.of(instructor);
    }

    public boolean existsById(Long id) {
        return instructorRepository.existsById(id);
    }
}
